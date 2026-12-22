package diary.diaryledger.service;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerPageVO;
import diary.common.entity.ledger.LedgerQuery;
import diary.common.entity.ledger.LedgerStatisticsVO;
import diary.common.entity.ledger.LedgerTag;

import java.util.List;

public interface DiaryLedgerQueryService {
    LedgerBill detail(Long id, Long coupleId);
    LedgerPageVO page(LedgerQuery query, Long coupleId);
    LedgerStatisticsVO statistics(String period, java.time.LocalDate date, Long coupleId);
    List<LedgerTag> tags(Long coupleId);
}
