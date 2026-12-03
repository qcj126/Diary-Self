package diary.diaryai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.common.enums.mq.DeadLetterStatusEnum;
import diary.diaryai.entity.ai.dto.AiTaskMessageDto;
import diary.diaryai.enums.aienum.AiTaskTypeEnum;
import diary.diaryai.mapper.AiDeadLetterMapper;
import diary.diaryai.properties.AiTaskProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** 将 AI Broker DLQ 消息归档到数据库，供管理员查询和重放。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiDeadLetterArchiveService {
    private final AiDeadLetterMapper deadLetterMapper;
    private final AiTaskProperties properties;
    private final ObjectMapper objectMapper;

    public void archive(MessageView messageView) {
        ByteBuffer body = messageView.getBody().duplicate();
        byte[] bytes = new byte[body.remaining()];
        body.get(bytes);
        String payload = new String(bytes, StandardCharsets.UTF_8);
        String messageId = messageView.getMessageId().toString();
        String originalTag = messageView.getTag().orElseGet(() -> resolveTag(payload));

        MqDeadLetterRecordPO record = MqDeadLetterRecordPO.builder()
                .consumerGroup(properties.getRocketmq().getAiTaskConsumerGroup())
                .originalTopic(properties.getRocketmq().getTaskTopic())
                .originalTag(originalTag)
                .messageId(messageId)
                .messageKey(messageView.getKeys().stream().findFirst().orElse(null))
                .payload(payload)
                .propertiesJson(writeProperties(messageView))
                .deliveryAttempt(messageView.getDeliveryAttempt())
                .status(DeadLetterStatusEnum.PENDING.name())
                .build();

        try {
            deadLetterMapper.insertDlqRecord(record);
            log.error("AI任务消息进入Broker DLQ并已归档, consumerGroup={}, originalTopic={}, tag={}, messageId={}, deliveryAttempt={}",
                    record.getConsumerGroup(), record.getOriginalTopic(), originalTag,
                    messageId, messageView.getDeliveryAttempt());
        } catch (DuplicateKeyException duplicateException) {
            log.info("AI DLQ消息已归档，忽略重复投递, consumerGroup={}, messageId={}",
                    record.getConsumerGroup(), messageId);
        }
    }

    private String resolveTag(String payload) {
        try {
            AiTaskMessageDto message = objectMapper.readValue(payload, AiTaskMessageDto.class);
            if (AiTaskTypeEnum.LOVE_RECORD_SENTIMENT_ANALYSIS.name().equals(message.getTaskType())) {
                return properties.getRocketmq().getTaskSentimentTag();
            }
            return properties.getRocketmq().getTaskNutrientTag();
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("AI DLQ消息缺少Tag且payload无法解析", exception);
        }
    }

    private String writeProperties(MessageView messageView) {
        try {
            return objectMapper.writeValueAsString(messageView.getProperties());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("AI DLQ消息属性序列化失败", exception);
        }
    }
}
