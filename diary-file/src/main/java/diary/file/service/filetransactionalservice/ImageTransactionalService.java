package diary.file.service.filetransactionalservice;

import diary.file.entity.po.ImagePO;
import diary.file.entity.po.ImageUploadSessionPO;
import diary.file.mq.event.ImageCleanEvent;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;

public interface ImageTransactionalService {
    void initSessionAndImage(ImagePO imagePO, ImageUploadSessionPO sessionPO);

    void completeMultipartUpload(String uploadId, Long userId, Long imageId);

    void failMultipartUpload(String uploadId, Long userId, Long imageId);

    boolean claimExpiredSession(ImageUploadSessionPO session);

    void cleanupExpiredSession(String uploadId, Long userId, Long imageId);

    int cleanupOrphanChunks(int limit);

    ConsumeResult cleanImage(ImageCleanEvent event);
}
