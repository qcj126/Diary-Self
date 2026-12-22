package diary.diaryledger.service;


import java.util.List;

public interface DiaryLedgerDeleteService {
    int deleteBills(List<Long> ids, Long coupleId);
    int deleteTag(String id, Long coupleId);
}
