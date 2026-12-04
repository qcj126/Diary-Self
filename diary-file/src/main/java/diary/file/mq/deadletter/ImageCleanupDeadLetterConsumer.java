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
        consumerGroup = "${diary.file.dead-letter.image-cleanup-archive-group:diary-file-image-cleanup-dlq-archive}",
        topic = "${diary.file.dead-letter.image-cleanup-topic:%DLQ%diary-file-image-cleanup-consumer}",
        tag = "*", sslEnabled = false)
public class ImageCleanupDeadLetterConsumer implements RocketMQListener {
    private final FileDeadLetterArchiveService archiveService;
    private final FileMqProperties properties;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        try {
            archiveService.archive(messageView, properties.getImageCleanupConsumerGroup(),
                    properties.getEventTopic(), properties.getImageDeletedTag());
            return ConsumeResult.SUCCESS;
        } catch (RuntimeException exception) {
            log.error("IMAGE_DELETED DLQ归档失败，等待RocketMQ重投, messageId={}",
                    messageView.getMessageId(), exception);
            return ConsumeResult.FAILURE;
        }
    }
}
