package diary.file.mapper;

import diary.file.entity.po.ImagePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ImageMapper {
    int singleAddImageToDb(
            ImagePO imagePO
    );

    ImagePO selectForUploadByIdAndUserId(
            @Param("imageId") Long imageId,
            @Param("userId") Long userId
    );

    ImagePO selectForThumbnailById(
            @Param("imageId") Long imageId
    );

    ImagePO selectAnyByIdAndUserId(
            @Param("imageId") Long imageId,
            @Param("userId") Long userId
    );

    ImagePO selectAnyByIdAndUserIdForUpdate(
            @Param("imageId") Long imageId,
            @Param("userId") Long userId
    );

    int updateDimensionsIfMissing(
            @Param("imageId") Long imageId,
            @Param("width") int width,
            @Param("height") int height
    );

    List<ImagePO> selectLatestTwoImagesForCarousel();

    int softDeleteOwnedImage(
            @Param("imageId") Long imageId,
            @Param("userId") Long userId
    );

    int softDeleteOwnedImages(
            @Param("imageIds") List<Long> imageIds,
            @Param("userId") Long userId
    );

    ImagePO selectImageStatusById(
            @Param("imageId") Long imageId
    );

    List<ImagePO> selectImageStatusesByIdsAndUserId(
            @Param("imageIds") List<Long> imageIds,
            @Param("userId") Long userId
    );

    int updateStatusIfCurrent(
            @Param("imageId") Long imageId,
            @Param("expectedStatus") int expectedStatus,
            @Param("targetStatus") int targetStatus
    );

    int completeUploadIfCurrent(
            @Param("imageId") Long imageId,
            @Param("expectedStatus") int expectedStatus,
            @Param("targetStatus") int targetStatus,
            @Param("boundStatus") String boundStatus
    );

    int softDeleteAbandonedUpload(
            @Param("imageId") Long imageId,
            @Param("userId") Long userId
    );

    ImagePO selectReadyByUserIdAndSha256(
            @Param("userId") Long userId,
            @Param("sha256") String sha256
    );

    ImagePO selectByUserIdAndSha256(
            @Param("userId") Long userId,
            @Param("sha256") String sha256
    );

    Integer updateIsBound(
            @Param("imageIds") Set<Long> imageIds,
            @Param("user") Long user,
            @Param("bound") String bound
    );

    List<ImagePO> selectReadyByUserIdAndImageIds(
            @Param("userId") Long userId,
            @Param("imageIds") List<Long> imageIds
    );

    List<ImagePO> selectExpiredAndSoftDeletedImage(
            @Param("batchCnt") Integer batchCnt
    );

    int hardDeleteByImageIds(
            @Param("imageIds") List<Long> imageIds
    );
}
