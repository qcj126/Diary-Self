package diary.diaryledger.impl;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerPageVO;
import diary.common.entity.ledger.LedgerQuery;
import diary.common.entity.ledger.LedgerStatisticsVO;
import diary.common.entity.ledger.LedgerTag;
import diary.common.exception.ParamIllegalException;
import diary.diaryledger.mapper.DiaryLedgerMapper;
import diary.diaryledger.service.DiaryLedgerQueryService;
import diary.diaryledger.service.LedgerScopeService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class DiaryLedgerQueryServiceImpl implements DiaryLedgerQueryService {
    private final DiaryLedgerMapper mapper;
    private final LedgerScopeService scope;

    @Override
    public LedgerBill detail(Long id, Long requestedCoupleId) {
        MyUtils.check().notNull(id, "账单ID");
        if (id <= 0) {
            throw new ParamIllegalException("账单ID必须为正数");
        }
        var bills = mapper.selectByIds(scope.coupleId(requestedCoupleId), List.of(id));
        if (bills.isEmpty()) {
            throw new ParamIllegalException("账单不存在或不属于当前账本");
        }
        return bills.getFirst();
    }

    @Override
    public LedgerPageVO page(LedgerQuery query, Long requestedCoupleId) {
        MyUtils.check().notNull(query, "查询条件");
        if (query.getPageIndex() == null) {
            query.setPageIndex(1);
        }
        if (query.getPageSize() == null) {
            query.setPageSize(10);
        }
        if (query.getPageIndex() < 1 || query.getPageSize() < 1 || query.getPageSize() > 100) {
            throw new ParamIllegalException("页码必须大于0，每页1至100条");
        }
        if (query.getStartDate() != null && query.getEndDate() != null
                && query.getStartDate().isAfter(query.getEndDate())) {
            throw new ParamIllegalException("开始日期不能晚于结束日期");
        }
        if (query.getType() != null && !List.of("expense", "income").contains(query.getType())) {
            throw new ParamIllegalException("收支类型错误");
        }
        if (query.getSortBy() != null && !List.of("date", "amount").contains(query.getSortBy())) {
            throw new ParamIllegalException("排序字段错误");
        }
        if (query.getDirection() != null && !List.of("asc", "desc").contains(query.getDirection())) {
            throw new ParamIllegalException("排序方向错误");
        }
        Long coupleId = scope.coupleId(requestedCoupleId);
        LedgerPageVO result = new LedgerPageVO();
        result.setRecords(mapper.selectPage(coupleId, query, (query.getPageIndex() - 1L) * query.getPageSize()));
        result.setSummary(mapper.selectSummary(coupleId, query));
        result.setMonths(mapper.selectMonths(coupleId));
        result.setPageIndex(query.getPageIndex());
        result.setPageSize(query.getPageSize());
        return result;
    }

    @Override
    public LedgerStatisticsVO statistics(String period, LocalDate date, Long requestedCoupleId) {
        MyUtils.check().notEmpty(period, "统计周期").notNull(date, "统计日期");
        LocalDate start;
        LocalDate end;
        switch (period) {
            case "week" -> { start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)); end = start.plusDays(6); }
            case "month" -> { start = date.withDayOfMonth(1); end = start.plusMonths(1).minusDays(1); }
            case "year" -> { start = date.withDayOfYear(1); end = start.plusYears(1).minusDays(1); }
            default -> throw new ParamIllegalException("统计周期仅支持week、month、year");
        }
        Long coupleId = scope.coupleId(requestedCoupleId);
        LedgerQuery query = new LedgerQuery();
        query.setStartDate(start);
        query.setEndDate(end);
        LedgerStatisticsVO result = new LedgerStatisticsVO();
        result.setStartDate(start);
        result.setEndDate(end);
        result.setSummary(mapper.selectSummary(coupleId, query));
        result.setAverage(result.getSummary().getExpense().divide(BigDecimal.valueOf("year".equals(period) ? 12 : ChronoUnit.DAYS.between(start, end) + 1), 2, RoundingMode.HALF_UP));
        result.setMaxBill(mapper.selectMax(coupleId, query));
        result.setCategories(mapper.selectGroups(coupleId, query, "tag"));
        result.setPayers(mapper.selectGroups(coupleId, query, "payer"));
        result.setTrend(mapper.selectGroups(coupleId, query, "year".equals(period) ? "month" : "day"));
        return result;
    }

    @Override
    public List<LedgerTag> tags(Long requestedCoupleId) {
        return mapper.selectTags(scope.coupleId(requestedCoupleId));
    }
}
