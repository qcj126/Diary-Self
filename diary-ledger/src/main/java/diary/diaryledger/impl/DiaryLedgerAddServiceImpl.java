package diary.diaryledger.impl;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerTag;
import diary.common.exception.ParamIllegalException;
import diary.common.exception.CustomException;
import diary.diaryledger.mapper.DiaryLedgerMapper;
import diary.diaryledger.service.DiaryLedgerAddService;
import diary.diaryledger.service.LedgerScopeService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DiaryLedgerAddServiceImpl implements DiaryLedgerAddService {
    private final DiaryLedgerMapper mapper;
    private final LedgerScopeService scope;
    private final LedgerBillValidator validator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> addBills(List<LedgerBill> bills, Long requestedCoupleId) {
        Long coupleId = scope.coupleId(requestedCoupleId);
        validator.validate(bills, coupleId);
        for (LedgerBill bill : bills) {
            bill.setId(MyUtils.getPrimaryKey());
        }
        if (mapper.insertBills(coupleId, bills) != bills.size()) {
            throw new CustomException("账单新增失败");
        }
        return bills.stream().map(LedgerBill::getId).toList();
    }

    @Override
    public LedgerTag addTag(LedgerTag tag, Long requestedCoupleId) {
        Long coupleId = scope.coupleId(requestedCoupleId);
        MyUtils.check().notNull(tag, "分类").notEmpty(tag.getName(), "分类名称")
                .notEmpty(tag.getIcon(), "图标").notEmpty(tag.getColor(), "颜色");
        tag.setName(tag.getName().trim());
        if (tag.getName().length() > 12 || tag.getIcon().length() > 16
                || !tag.getColor().matches("#[0-9a-fA-F]{6}")) {
            throw new ParamIllegalException("分类名称、图标或颜色格式错误");
        }
        if (mapper.selectTags(coupleId).stream().anyMatch(item -> item.getName().equals(tag.getName()))) {
            throw new ParamIllegalException("分类名称已存在");
        }
        tag.setId(String.valueOf(MyUtils.getPrimaryKey()));
        tag.setCustom(true);
        tag.setUsageCount(0);
        mapper.insertTag(coupleId, tag);
        return tag;
    }
}
