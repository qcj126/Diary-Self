package diary.file.mq.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import diary.common.exception.ConflictException;
import diary.file.entity.mq.po.FileMqOutboxPO;
import diary.file.entity.po.ImagePO;
import diary.file.mq.event.ImageUploadedEvent;
import diary.file.property.FileMqProperties;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

import static diary.file.consts.FileMqProtocolConst.EVENT_ID_PREFIX;
import static diary.file.consts.FileMqProtocolConst.IMAGE_UPLOADED_EVENT_TYPE;
import static diary.file.consts.FileMqProtocolConst.IMAGE_UPLOADED_SCHEMA_VERSION;
import static diary.file.enums.FileMqOutboxStatusEnum.NEW;
import static diary.file.utils.CanonicalFormUtil.canonicalUploadedEventForm;
import static diary.utils.common.MyUtils.writeJson;

/**
 * 构造并核验 IMAGE_UPLOADED Outbox 数据。
 *
 * <p>该组件不访问数据库、不发送 RocketMQ，也不包含事务。事件 JSON 只在首次落库时生成，
 * Outbox 后续重试必须复用数据库中已经持久化的 payload。</p>
 */
@Component
@RequiredArgsConstructor
public class ImageUploadedOutboxFactory {
    private final FileMqProperties properties;
    private final ObjectMapper objectMapper;

    public FileMqOutboxPO create(ImagePO image) {
        validateImage(image);

        long outboxId = MyUtils.getPrimaryKey();
        String eventId = EVENT_ID_PREFIX + outboxId;
        LocalDateTime now = LocalDateTime.now();
        long occurredTime = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

        ImageUploadedEvent event = ImageUploadedEvent.builder()
                .eventId(eventId)
                .schemaVersion(IMAGE_UPLOADED_SCHEMA_VERSION)
                .eventType(IMAGE_UPLOADED_EVENT_TYPE)
                .imageId(image.getId())
                .objectKey(image.getObjectKey())
                .originalName(image.getOriginalName())
                .occurredTime(occurredTime)
                .build();

        return FileMqOutboxPO.builder()
                .id(outboxId)
                .eventId(eventId)
                .imageId(image.getId())
                .eventType(IMAGE_UPLOADED_EVENT_TYPE)
                .topic(properties.getEventTopic())
                .tag(properties.getImageUploadedTag())
                .messageKey(eventId)
                .payload(writeJson(canonicalUploadedEventForm(event), "图片上传消息序列化失败"))
                .schemaVersion(IMAGE_UPLOADED_SCHEMA_VERSION)
                .status(NEW.name())
                .retryCount(0)
                .maxRetries(properties.getOutboxMaxRetries())
                .nextRetryTime(now)
                .versionId(0)
                .build();
    }

    private void validateImage(ImagePO image) {
        MyUtils.check()
                .notNull(image, "image")
                .notNull(image.getId(), "imageId")
                .notEmpty(image.getObjectKey(), "objectKey")
                .notEmpty(image.getOriginalName(), "originalName");
    }
}
