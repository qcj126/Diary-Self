package diary.file.service.mq;

import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.common.entity.mq.vo.MqDeadLetterItemVO;
import diary.common.entity.mq.vo.MqDeadLetterPageVO;
import diary.common.enums.mq.DeadLetterSourceEnum;
import diary.common.enums.mq.DeadLetterStatusEnum;
import diary.common.exception.ParamIllegalException;
import diary.file.entity.mq.po.FileMqOutboxPO;
import diary.file.mapper.FileDeadLetterMapper;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FileDeadLetterQueryService {
    private static final int MAX_PAGE_SIZE = 100;
    private final FileDeadLetterMapper deadLetterMapper;

    public MqDeadLetterPageVO query(DeadLetterSourceEnum source, String status,
                                    Integer pageNum, Integer pageSize) {
        MyUtils.check().notNull(source, "source").notNull(pageNum, "pageNum").notNull(pageSize, "pageSize");
        if (pageNum < 0 || pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new ParamIllegalException("pageNum不能小于0，pageSize必须在1到100之间");
        }
        int offset = Math.multiplyExact(pageNum, pageSize);
        if (source == DeadLetterSourceEnum.OUTBOX_DEAD) {
            List<MqDeadLetterItemVO> records = deadLetterMapper.selectDeadOutbox(offset, pageSize)
                    .stream().map(this::toOutboxVO).toList();
            return page(records, deadLetterMapper.countDeadOutbox(), pageNum, pageSize);
        }

        String normalizedStatus = normalizeDlqStatus(status);
        List<MqDeadLetterItemVO> records = deadLetterMapper.selectDlqRecords(normalizedStatus, offset, pageSize)
                .stream().map(this::toDlqVO).toList();
        return page(records, deadLetterMapper.countDlqRecords(normalizedStatus), pageNum, pageSize);
    }

    private String normalizeDlqStatus(String status) {
        if (status == null || status.isBlank()) return null;
        try {
            return DeadLetterStatusEnum.valueOf(status.trim().toUpperCase()).name();
        } catch (IllegalArgumentException exception) {
            throw new ParamIllegalException("DLQ状态只支持PENDING、REPLAYING、REPLAYED");
        }
    }

    private MqDeadLetterItemVO toDlqVO(MqDeadLetterRecordPO record) {
        return MqDeadLetterItemVO.builder()
                .source(DeadLetterSourceEnum.BROKER_DLQ.name()).id(record.getId())
                .consumerGroup(record.getConsumerGroup()).topic(record.getOriginalTopic()).tag(record.getOriginalTag())
                .messageId(record.getMessageId()).messageKey(record.getMessageKey()).payload(record.getPayload())
                .status(record.getStatus()).attemptCount(record.getDeliveryAttempt()).lastError(record.getLastError())
                .createTime(record.getCreateTime()).updateTime(record.getUpdateTime()).replayTime(record.getReplayTime())
                .build();
    }

    private MqDeadLetterItemVO toOutboxVO(FileMqOutboxPO outbox) {
        return MqDeadLetterItemVO.builder()
                .source(DeadLetterSourceEnum.OUTBOX_DEAD.name()).id(outbox.getId())
                .topic(outbox.getTopic()).tag(outbox.getTag()).messageId(outbox.getBrokerMessageId())
                .messageKey(outbox.getMessageKey()).eventType(outbox.getEventType()).payload(outbox.getPayload())
                .status(outbox.getStatus()).attemptCount(outbox.getRetryCount()).lastError(outbox.getLastError())
                .createTime(outbox.getCreateTime()).updateTime(outbox.getUpdateTime()).build();
    }

    private MqDeadLetterPageVO page(List<MqDeadLetterItemVO> records, long total,
                                    int pageNum, int pageSize) {
        return MqDeadLetterPageVO.builder().records(records).total(total)
                .pageNum(pageNum).pageSize(pageSize).build();
    }
}
