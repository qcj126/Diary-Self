package diary.record.service;

import diary.record.entity.dto.RecordDTO;

/**
 * 共同记录删除业务接口。
 */
public interface RecordDeleteService {
    String deleteRecord(RecordDTO recordDTO);
}
