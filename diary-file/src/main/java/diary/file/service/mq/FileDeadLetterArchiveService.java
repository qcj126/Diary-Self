package diary.file.service.mq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.common.enums.mq.DeadLetterStatusEnum;
import diary.file.mapper.FileDeadLetterMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** 将 Broker DLQ 消息可靠归档到 diary-file 数据库。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileDeadLetterArchiveService {
    private final FileDeadLetterMapper deadLetterMapper;
    private final ObjectMapper objectMapper;

    public void archive(MessageView messageView, String originalConsumerGroup,
                        String originalTopic, String fallbackTag) {
        ByteBuffer body = messageView.getBody().duplicate();
        byte[] bytes = new byte[body.remaining()];
        body.get(bytes);
        String messageId = messageView.getMessageId().toString();
        String originalTag = messageView.getTag().orElse(fallbackTag);

        MqDeadLetterRecordPO record = MqDeadLetterRecordPO.builder()
                .consumerGroup(originalConsumerGroup)
                .originalTopic(originalTopic)
                .originalTag(originalTag)
                .messageId(messageId)
                .messageKey(messageView.getKeys().stream().findFirst().orElse(null))
                .payload(new String(bytes, StandardCharsets.UTF_8))
                .propertiesJson(writeProperties(messageView))
                .deliveryAttempt(messageView.getDeliveryAttempt())
                .status(DeadLetterStatusEnum.PENDING.name())
                .build();

        try {
            deadLetterMapper.insertDlqRecord(record);
            log.error("文件消息进入Broker DLQ并已归档, consumerGroup={}, originalTopic={}, tag={}, messageId={}, deliveryAttempt={}",
                    originalConsumerGroup, originalTopic, originalTag, messageId, messageView.getDeliveryAttempt());
        } catch (DuplicateKeyException duplicateException) {
            log.info("文件DLQ消息已归档，忽略重复投递, consumerGroup={}, messageId={}",
                    originalConsumerGroup, messageId);
        }
    }

    private String writeProperties(MessageView messageView) {
        try {
            return objectMapper.writeValueAsString(messageView.getProperties());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("DLQ消息属性序列化失败", exception);
        }
    }
}
