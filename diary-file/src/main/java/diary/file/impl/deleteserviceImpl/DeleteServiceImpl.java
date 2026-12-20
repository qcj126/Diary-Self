package diary.file.impl.deleteserviceImpl;

import diary.file.entity.model.ImageObjectKey;
import diary.file.entity.mq.po.FileMqOutboxPO;
import diary.file.entity.po.ImagePO;
import diary.file.mapper.FileMqOutboxMapper;
import diary.file.mapper.ImageMapper;
import diary.file.mq.event.ImageCleanEvent;
import diary.file.property.FileMqProperties;
import diary.file.service.deleteservice.DeleteService;
import diary.file.service.filetransactionalservice.OutboxTransactionalService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static diary.file.consts.FileMqProtocolConst.EVENT_ID_PREFIX;
import static diary.file.consts.FileMqProtocolConst.IMAGE_DELETED_EVENT_TYPE;
import static diary.file.consts.FileMqProtocolConst.IMAGE_UPLOADED_SCHEMA_VERSION;
import static diary.file.enums.FileMqOutboxStatusEnum.NEW;
import static diary.file.utils.CanonicalFormUtil.canonicalImageCleanPayloadForm;
import static diary.utils.common.MyUtils.writeJson;

/** 图片删除入口。OSS对象由可靠IMAGE_DELETED事件异步清理。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteServiceImpl implements DeleteService {
    private final OutboxTransactionalService outboxTranService;
    private final FileMqProperties fileMqProperties;
    private final ImageMapper imageMapper;

    @Override
    public Integer cleanImage() {
        Integer cleanBatchSize = fileMqProperties.getPublisherBatchSize();
        List<ImagePO> imagePOS = imageMapper.selectExpiredAndSoftDeletedImage(cleanBatchSize);
        if (imagePOS == null || imagePOS.isEmpty()) {
            return 0;
        }
        long outboxId = MyUtils.getPrimaryKey();
        String eventId = EVENT_ID_PREFIX + outboxId;
        LocalDateTime now = LocalDateTime.now();
        ImageCleanEvent payload = new ImageCleanEvent();
        payload.setSchemaVersion(IMAGE_UPLOADED_SCHEMA_VERSION);
        payload.setEventId(eventId);
        payload.setEventType(IMAGE_DELETED_EVENT_TYPE);

        List<ImageObjectKey> imageObjectKeys = new ArrayList<>();
        for (ImagePO imagePO : imagePOS) {
            imageObjectKeys.add(new ImageObjectKey(imagePO.getId(), imagePO.getObjectKey()));
        }
        payload.setImageInfos(imageObjectKeys);

        FileMqOutboxPO fileMqOutboxPO = FileMqOutboxPO.builder()
                .id(outboxId)
                .eventId(eventId)
                .eventType(IMAGE_DELETED_EVENT_TYPE)
                .topic(fileMqProperties.getEventTopic())
                .tag(fileMqProperties.getImageDeletedTag())
                .messageKey(eventId)
                .payload(writeJson(canonicalImageCleanPayloadForm(payload), "图片删除消息序列化失败"))
                .schemaVersion(IMAGE_UPLOADED_SCHEMA_VERSION)
                .status(NEW.name())
                .retryCount(0)
                .maxRetries(fileMqProperties.getOutboxMaxRetries())
                .nextRetryTime(now)
                .versionId(0)
                .build();
        outboxTranService.insertOutbox(fileMqOutboxPO);
        return imagePOS.size();
    }
}
