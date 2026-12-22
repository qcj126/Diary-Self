package diary.diaryledger.service;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerTag;

import java.util.List;

public interface DiaryLedgerAddService {
    List<Long> addBills(List<LedgerBill> bills, Long coupleId);
    LedgerTag addTag(LedgerTag tag, Long coupleId);
}
