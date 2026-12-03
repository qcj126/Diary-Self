package diary.file.mq;

import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.common.enums.mq.DeadLetterStatusEnum;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class MqDeadLetterModelTest {

    @Test
    void shouldKeepReplayStateAndOriginalMessageData() {
        MqDeadLetterRecordPO record = MqDeadLetterRecordPO.builder()
                .consumerGroup("diary-file-image-ready-consumer")
                .originalTopic("diary-file-event")
                .originalTag("IMAGE_UPLOADED")
                .messageId("message-1")
                .payload("{\"eventId\":\"event-1\"}")
                .deliveryAttempt(4)
                .status(DeadLetterStatusEnum.PENDING.name())
                .build();

        assertThat(record.getStatus()).isEqualTo("PENDING");
        assertThat(record.getPayload()).contains("event-1");
        assertThat(DeadLetterStatusEnum.values())
                .containsExactly(DeadLetterStatusEnum.PENDING,
                        DeadLetterStatusEnum.REPLAYING, DeadLetterStatusEnum.REPLAYED);
    }

    @Test
    void migrationShouldPreventDuplicateArchive() throws IOException {
        String ddl;
        try (var input = getClass().getResourceAsStream("/sql/mq_dead_letter_record.sql")) {
            assertThat(input).isNotNull();
            ddl = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }

        assertThat(ddl).contains("unique (consumer_group, message_id)");
        assertThat(ddl).contains("status              varchar(32) default 'PENDING'");
        assertThat(ddl).contains("version_id");
    }
}
