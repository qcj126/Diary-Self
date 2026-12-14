package diary.record.service;

import diary.record.entity.dto.RecordDTO;

/**
 * 共同记录修改业务接口。
 */
public interface RecordUpdateService {
    String updateRecord(RecordDTO recordDTO);
}
