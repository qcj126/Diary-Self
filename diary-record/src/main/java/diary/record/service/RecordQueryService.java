package diary.record.service;

import diary.record.entity.vo.RecordVO;

import java.util.List;

/**
 * 共同记录查询业务接口。
 */
public interface RecordQueryService {
    RecordVO queryRecordDetail(Long id, Long coupleId);

    List<RecordVO> queryRecords(Integer pageIndex, Integer pageSize, Long coupleId);
}
