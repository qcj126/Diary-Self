package diary.file.mapper;

import diary.file.entity.po.ImageReferencePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ImageReferenceMapper {
    ImageReferencePO selectExact(
            @Param("userId") Long userId,
            @Param("imageId") Long imageId,
            @Param("businessType") String businessType,
            @Param("businessId") Long businessId,
            @Param("usageType") String usageType
    );

    int insert(ImageReferencePO reference);

    List<ImageReferencePO> selectReferences(
            @Param("businessId") Long businessId,
            @Param("businessType") String businessType,
            @Param("userId") Long userId,
            @Param("removeImageIds") List<Long> removeImageIds
    );

    int deleteReferences(List<Long> removeImageIds);
}
