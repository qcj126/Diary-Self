package diary.record.mapper;

import diary.record.entity.po.RecordPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RecordMapper {
    int insertRecord(RecordPO recordPO);

    RecordPO selectRecord(String clientReqId, Long coupleId);
}
