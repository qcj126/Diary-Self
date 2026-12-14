package diary.record.mapper;

import diary.record.entity.po.RecordImagePO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RecordImageMapper {
    int insertBatchRecordImage(List<RecordImagePO> recordImagePOS);
}
