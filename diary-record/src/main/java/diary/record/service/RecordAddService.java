package diary.record.service;

import diary.record.entity.dto.RecordDTO;
import diary.record.entity.vo.InsertStatusVO;

/**
 * 共同记录新增业务接口。
 */
public interface RecordAddService {
    InsertStatusVO insertRecord(RecordDTO recordDTO);
}
