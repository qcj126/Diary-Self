package diary.diaryledger.impl;

import diary.common.exception.ParamIllegalException;
import diary.diaryledger.mapper.DiaryLedgerMapper;
import diary.diaryledger.service.DiaryLedgerDeleteService;
import diary.diaryledger.service.LedgerScopeService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DiaryLedgerDeleteServiceImpl implements DiaryLedgerDeleteService {
    private final DiaryLedgerMapper mapper;
    private final LedgerScopeService scope;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteBills(List<Long> ids, Long requestedCoupleId) {
        Long coupleId = scope.coupleId(requestedCoupleId);
        MyUtils.check().notNull(ids, "账单ID").listNotEmpty(ids, "账单ID").listNotContainsEmpty(ids, "账单ID");
        if (ids.size() > 200 || ids.stream().anyMatch(id -> id <= 0)
                || ids.stream().distinct().count() != ids.size()) {
            throw new ParamIllegalException("账单ID必须为正数且不能重复，一次最多200笔");
        }
        if (mapper.selectByIds(coupleId, ids).size() != ids.size()) {
            throw new ParamIllegalException("部分账单不存在或不属于当前账本");
        }
        return mapper.deleteBills(coupleId, ids);
    }

    @Override
    public int deleteTag(String id, Long requestedCoupleId) {
        Long coupleId = scope.coupleId(requestedCoupleId);
        MyUtils.check().notEmpty(id, "分类ID");
        if (mapper.deleteTag(coupleId, id) != 1) {
            throw new ParamIllegalException("分类不存在、为默认分类或仍被账单使用");
        }
        return 1;
    }
}
