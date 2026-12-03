package diary.file.service.mq;

import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.common.enums.mq.DeadLetterSourceEnum;
import diary.common.exception.ConflictException;
import diary.file.entity.mq.po.FileMqOutboxPO;
import diary.file.mapper.FileDeadLetterMapper;
import org.apache.rocketmq.client.apis.message.MessageId;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.apache.rocketmq.client.core.RocketMQClientTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileDeadLetterReplayServiceTest {
    private FileDeadLetterMapper mapper;
    private RocketMQClientTemplate template;
    private FileDeadLetterReplayService service;

    @BeforeEach
    void setUp() {
        mapper = mock(FileDeadLetterMapper.class);
        template = mock(RocketMQClientTemplate.class);
        service = new FileDeadLetterReplayService(mapper, template);
    }

    @Test
    void onlyOneAdminCanReplayDeadOutbox() {
        FileMqOutboxPO outbox = FileMqOutboxPO.builder().id(1L).eventId("event-1").versionId(2).build();
        when(mapper.selectDeadOutboxById(1L)).thenReturn(outbox);
        when(mapper.replayDeadOutbox(1L, 2)).thenReturn(0);

        assertThatThrownBy(() -> service.replay(DeadLetterSourceEnum.OUTBOX_DEAD, 1L, 100L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void dlqReplaySendsOriginalPayloadAndMarksReplayed() {
        MqDeadLetterRecordPO record = MqDeadLetterRecordPO.builder()
                .id(2L).originalTopic("diary-file-event").originalTag("IMAGE_UPLOADED")
                .messageId("old-message").messageKey("event-1").payload("{\"eventId\":\"event-1\"}")
                .status("PENDING").versionId(0).build();
        SendReceipt receipt = mock(SendReceipt.class);
        MessageId messageId = mock(MessageId.class);
        when(messageId.toString()).thenReturn("new-message");
        when(receipt.getMessageId()).thenReturn(messageId);
        when(mapper.selectDlqRecordById(2L)).thenReturn(record);
        when(mapper.claimDlqReplay(2L, 0)).thenReturn(1);
        when(template.syncSendNormalMessage(anyString(), any(Message.class))).thenReturn(receipt);
        when(mapper.markDlqReplayed(2L, "new-message")).thenReturn(1);

        var result = service.replay(DeadLetterSourceEnum.BROKER_DLQ, 2L, 100L);

        assertThat(result.getReplayedMessageId()).isEqualTo("new-message");
        verify(template).syncSendNormalMessage(anyString(), any(Message.class));
    }
}
