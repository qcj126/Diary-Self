package diary.diaryledger.impl;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerTag;
import diary.common.exception.ParamIllegalException;
import diary.diaryledger.mapper.DiaryLedgerMapper;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 新增和修改共用完整账单校验，分类只批量查询一次。 */
@Component
@RequiredArgsConstructor
public class LedgerBillValidator {
    private final DiaryLedgerMapper mapper;

    public void validate(List<LedgerBill> bills, Long coupleId) {
        MyUtils.check().notNull(bills, "账单").listNotEmpty(bills, "账单").listNotContainsEmpty(bills, "账单");
        if (bills.size() > 200) {
            throw new ParamIllegalException("一次最多操作200笔账单");
        }
        Set<String> tagIds = mapper.selectTags(coupleId).stream().map(LedgerTag::getId).collect(Collectors.toSet());
        for (LedgerBill bill : bills) {
            MyUtils.check().notNull(bill.getDate(), "日期").notNull(bill.getAmount(), "金额")
                    .notEmpty(bill.getTitle(), "事项").notEmpty(bill.getPayer(), "付款人")
                    .notEmpty(bill.getPayment(), "支付方式").notEmpty(bill.getTagId(), "分类");
            if (!tagIds.contains(bill.getTagId())) {
                throw new ParamIllegalException("分类不存在或不属于当前账本");
            }
            if (!"expense".equals(bill.getType()) && !"income".equals(bill.getType())) {
                throw new ParamIllegalException("收支类型错误");
            }
            if (bill.getAmount().signum() <= 0 || bill.getAmount().scale() > 2
                    || bill.getAmount().compareTo(new BigDecimal("999999999999.99")) > 0) {
                throw new ParamIllegalException("金额必须大于0，最多12位整数和2位小数");
            }
            bill.setTitle(bill.getTitle().trim());
            bill.setPayer(bill.getPayer().trim());
            bill.setPayment(bill.getPayment().trim());
            bill.setNote(bill.getNote() == null ? "" : bill.getNote().trim());
            if (bill.getTitle().length() > 64 || bill.getPayer().length() > 32
                    || bill.getPayment().length() > 16 || bill.getNote().length() > 255) {
                throw new ParamIllegalException("事项、付款人、支付方式或备注超出长度限制");
            }
        }
    }
}
