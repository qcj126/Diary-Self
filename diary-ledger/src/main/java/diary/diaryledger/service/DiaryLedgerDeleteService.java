package diary.diaryledger.service;


import java.util.List;

public interface DiaryLedgerDeleteService {
    int deleteBills(List<Long> ids);
    int deleteTag(String id);
}
