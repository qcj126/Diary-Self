package diary.record.mapper;

import diary.record.entity.po.RecordImagePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecordImageMapper {
    int insertBatchRecordImage(List<RecordImagePO> recordImagePOS);

    List<RecordImagePO> selectByRecordIds(
            @Param("recordIds") List<Long> recordIds,
            @Param("coupleId") Long coupleId
    );

    int deleteByRecordIdAndCoupleId(
            @Param("recordId") Long recordId,
            @Param("coupleId") Long coupleId
    );

    int deleteByRecordIdAndImageIds(
            @Param("imageIds") List<Long> imageIds,
            @Param("recordId") Long recordId,
            @Param("coupleId") Long coupleId
    );
}
