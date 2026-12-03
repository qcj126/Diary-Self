package diary.diaryai.service;

import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.common.entity.mq.vo.MqDeadLetterReplayVO;
import diary.common.enums.mq.DeadLetterSourceEnum;
import diary.common.enums.mq.DeadLetterStatusEnum;
import diary.common.exception.ConflictException;
import diary.common.exception.CustomException;
import diary.common.exception.NullResultException;
import diary.diaryai.entity.mq.po.MqOutboxPO;
import diary.diaryai.mapper.AiDeadLetterMapper;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.apache.rocketmq.client.core.RocketMQClientTemplate;
import org.apache.rocketmq.client.support.RocketMQHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import static org.springframework.util.StringUtils.truncate;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiDeadLetterReplayService {
    private final AiDeadLetterMapper deadLetterMapper;
    private final AiDeadLetterStateService stateService;
    private final RocketMQClientTemplate rocketMQClientTemplate;

    public MqDeadLetterReplayVO replay(DeadLetterSourceEnum source, Long id, Long operatorId) {
        MyUtils.check().notNull(source, "source").notNull(id, "id").notNull(operatorId, "operatorId");
        return source == DeadLetterSourceEnum.OUTBOX_DEAD
                ? replayOutbox(id, operatorId) : replayDlq(id, operatorId);
    }

    private MqDeadLetterReplayVO replayOutbox(Long id, Long operatorId) {
        MqOutboxPO outbox = deadLetterMapper.selectDeadOutboxById(id);
        if (outbox == null) throw new NullResultException("未找到可重放的AI Outbox DEAD记录: " + id);
        try {
            stateService.replayDeadOutbox(outbox);
        } catch (ConflictException exception) {
            log.warn("AI Outbox DEAD重放抢占失败, outboxId={}, operatorId={}", id, operatorId);
            throw exception;
        }
        log.info("管理员已将AI Outbox DEAD恢复为RETRY_WAIT, outboxId={}, eventId={}, taskId={}, operatorId={}",
                id, outbox.getEventId(), outbox.getAggregateId(), operatorId);
        return MqDeadLetterReplayVO.builder().source(DeadLetterSourceEnum.OUTBOX_DEAD.name()).id(id)
                .status("RETRY_WAIT").message("已进入Outbox待发送队列").build();
    }

    private MqDeadLetterReplayVO replayDlq(Long id, Long operatorId) {
        MqDeadLetterRecordPO record = deadLetterMapper.selectDlqRecordById(id);
        if (record == null) throw new NullResultException("未找到AI Broker DLQ记录: " + id);
        if (record.getOriginalTag() == null || record.getOriginalTag().isBlank()) {
            throw new ConflictException("原消息Tag缺失，不能安全重放");
        }
        if (deadLetterMapper.claimDlqReplay(id, record.getVersionId()) != 1) {
            log.warn("AI DLQ重放抢占失败, deadLetterId={}, operatorId={}, currentStatus={}",
                    id, operatorId, record.getStatus());
            throw new ConflictException("该DLQ已被另一位管理员处理，请刷新列表");
        }

        log.info("管理员开始重放AI DLQ, deadLetterId={}, originalMessageId={}, operatorId={}",
                id, record.getMessageId(), operatorId);
        try {
            Message<String> message = MessageBuilder.withPayload(record.getPayload())
                    .setHeader(RocketMQHeaders.KEYS, record.getMessageKey()).build();
            String destination = record.getOriginalTopic() + ":" + record.getOriginalTag();
            SendReceipt receipt = rocketMQClientTemplate.syncSendNormalMessage(destination, message);
            String replayedMessageId = receipt.getMessageId().toString();
            if (deadLetterMapper.markDlqReplayed(id, replayedMessageId) != 1) {
                throw new IllegalStateException("重放成功但AI DLQ状态更新失败");
            }
            log.info("AI DLQ重放成功, deadLetterId={}, originalMessageId={}, replayedMessageId={}, operatorId={}",
                    id, record.getMessageId(), replayedMessageId, operatorId);
            return MqDeadLetterReplayVO.builder().source(DeadLetterSourceEnum.BROKER_DLQ.name()).id(id)
                    .status(DeadLetterStatusEnum.REPLAYED.name()).message("已重新发送到原Topic")
                    .replayedMessageId(replayedMessageId).build();
        } catch (RuntimeException exception) {
            String reason = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
            String error = truncate(reason, 500);
            int reset = deadLetterMapper.resetDlqReplay(id, error);
            log.error("AI DLQ重放失败，已恢复为PENDING, deadLetterId={}, operatorId={}, resetRows={}",
                    id, operatorId, reset, exception);
            throw new CustomException("DLQ重放失败，请排查RocketMQ后重试");
        }
    }
}
