package diary.diaryledger.impl;

import diary.common.entity.ledger.LedgerBill;
import diary.common.exception.ParamIllegalException;
import diary.diaryledger.mapper.DiaryLedgerMapper;
import diary.diaryledger.service.DiaryLedgerUpdateService;
import diary.diaryledger.service.LedgerScopeService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DiaryLedgerUpdateServiceImpl implements DiaryLedgerUpdateService {
    private final DiaryLedgerMapper mapper;
    private final LedgerScopeService scope;
    private final LedgerBillValidator validator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateBills(List<LedgerBill> bills, Long requestedCoupleId) {
        Long coupleId = scope.coupleId(requestedCoupleId);
        validator.validate(bills, coupleId);
        List<Long> ids = bills.stream().map(LedgerBill::getId).toList();
        MyUtils.check().listNotContainsEmpty(ids, "账单ID");
        if (ids.stream().anyMatch(id -> id <= 0) || ids.stream().distinct().count() != ids.size()) {
            throw new ParamIllegalException("账单ID必须为正数且不能重复");
        }
        if (mapper.selectByIds(coupleId, ids).size() != ids.size()) {
            throw new ParamIllegalException("部分账单不存在或不属于当前账本");
        }
        mapper.updateBills(coupleId, bills);
        return bills.size();
    }
}
