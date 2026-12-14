package diary.record.mapper;

import diary.record.entity.po.RecordPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RecordMapper {
    int insertRecord(RecordPO recordPO);

    RecordPO selectRecord(
            @Param("clientReqId") String clientReqId,
            @Param("coupleId") Long coupleId
    );

    RecordPO selectRecordByIdAndCoupleId(RecordPO recordPO);

    int updateRecord(RecordPO recordPO);
}
