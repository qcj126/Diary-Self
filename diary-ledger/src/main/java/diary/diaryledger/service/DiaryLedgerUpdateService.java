package diary.diaryledger.service;

import diary.common.entity.ledger.LedgerBill;

import java.util.List;

public interface DiaryLedgerUpdateService {
    int updateBills(List<LedgerBill> bills, Long coupleId);
}
