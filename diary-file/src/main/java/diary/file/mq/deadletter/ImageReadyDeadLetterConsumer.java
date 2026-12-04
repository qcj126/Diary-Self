package diary.file.mq.deadletter;

import diary.file.property.FileMqProperties;
import diary.file.service.mq.FileDeadLetterArchiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.annotation.RocketMQMessageListener;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "diary.file.dead-letter",
        name = "listener-enabled",
        havingValue = "true"
)
@RocketMQMessageListener(
        consumerGroup = "${diary.file.dead-letter.image-ready-archive-group:diary-file-image-ready-dlq-archive}",
        topic = "${diary.file.dead-letter.image-ready-topic:%DLQ%diary-file-image-ready-consumer}",
        tag = "*", sslEnabled = false)
public class ImageReadyDeadLetterConsumer implements RocketMQListener {
    private final FileDeadLetterArchiveService archiveService;
    private final FileMqProperties properties;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        try {
            archiveService.archive(messageView, properties.getImageReadyConsumerGroup(),
                    properties.getEventTopic(), properties.getImageUploadedTag());
            return ConsumeResult.SUCCESS;
        } catch (RuntimeException exception) {
            log.error("IMAGE_UPLOADED DLQ归档失败，等待RocketMQ重投, messageId={}",
                    messageView.getMessageId(), exception);
            return ConsumeResult.FAILURE;
        }
    }
}
