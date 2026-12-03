package diary.diaryai.outbox;

import diary.diaryai.service.AiDeadLetterArchiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.annotation.RocketMQMessageListener;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        consumerGroup = "${diary.ai.dead-letter.task-archive-group:diary-ai-task-dlq-archive}",
        topic = "${diary.ai.dead-letter.task-topic:%DLQ%diary-ai-task-workers}",
        tag = "*", sslEnabled = false)
public class AiTaskDeadLetterConsumer implements RocketMQListener {
    private final AiDeadLetterArchiveService archiveService;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        try {
            archiveService.archive(messageView);
            return ConsumeResult.SUCCESS;
        } catch (RuntimeException exception) {
            log.error("AI任务DLQ归档失败，等待RocketMQ重投, messageId={}",
                    messageView.getMessageId(), exception);
            return ConsumeResult.FAILURE;
        }
    }
}
