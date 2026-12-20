package diary.file.mq.outbox;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSSException;
import com.fasterxml.jackson.databind.ObjectMapper;
import diary.file.entity.model.ImageObjectKey;
import diary.file.entity.po.ThumbnailPO;
import diary.file.mapper.ThumbnailMapper;
import diary.file.mq.event.ImageCleanEvent;
import diary.file.property.FileMqProperties;
import diary.file.service.filetransactionalservice.ImageTransactionalService;
import diary.file.service.oss.OssStorageService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Select;
import org.apache.rocketmq.client.annotation.RocketMQMessageListener;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static diary.file.consts.FileMqProtocolConst.IMAGE_DELETED_EVENT_TYPE;
import static diary.file.consts.FileMqProtocolConst.IMAGE_DELETED_SCHEMA_VERSION;

/** 幂等清理已逻辑删除图片的OSS原图和缩略图。 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        consumerGroup = "${diary.file.rocketmq.image-cleanup-consumer-group:diary-file-image-cleanup-consumer}",
        topic = "${diary.file.rocketmq.event-topic:diary-file-event}",
        tag = "${diary.file.rocketmq.image-deleted-tag:IMAGE_DELETED}",
        sslEnabled = false
)
public class ImageDeleteConsumer implements RocketMQListener {
    private final ObjectMapper objectMapper;
    private final ImageTransactionalService imageTranService;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        final ImageCleanEvent event;
        try {
            ByteBuffer body = messageView.getBody();
            byte[] bytes = new byte[body.remaining()];
            body.get(bytes);
            event = objectMapper.readValue(bytes, ImageCleanEvent.class);
            validate(event);
        } catch (Exception exception) {
            log.error("非法IMAGE_DELETED消息，已停止重试, messageId={}", messageView.getMessageId(), exception);
            return ConsumeResult.SUCCESS;
        }

        return imageTranService.cleanImage(event);
    }

    private void validate(ImageCleanEvent event) {
        if (event == null || event.getEventId() == null || event.getEventId().isBlank()
                || !Objects.equals(event.getSchemaVersion(), IMAGE_DELETED_SCHEMA_VERSION)
                || !Objects.equals(event.getEventType(), IMAGE_DELETED_EVENT_TYPE)) {
            throw new IllegalArgumentException("IMAGE_DELETED消息字段或协议版本不合法");
        }
        List<ImageObjectKey> imageInfos = event.getImageInfos();
        MyUtils.check()
                .listNotEmpty(imageInfos, "图片信息不能为空")
                .listNotContainsEmpty(imageInfos, "图片信息不能包含空值");
    }
}
