package diary.diaryai.service;

import diary.common.exception.ConflictException;
import diary.diaryai.entity.mq.po.MqOutboxPO;
import diary.diaryai.mapper.AiDeadLetterMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiDeadLetterStateServiceTest {

    @Test
    void successfulOutboxClaimAlsoRestoresDeadLetterTask() {
        AiDeadLetterMapper mapper = mock(AiDeadLetterMapper.class);
        AiDeadLetterStateService service = new AiDeadLetterStateService(mapper);
        MqOutboxPO outbox = MqOutboxPO.builder().id(1L).versionId(3).build();
        when(mapper.replayDeadOutbox(1L, 3)).thenReturn(1);

        service.replayDeadOutbox(outbox);

        verify(mapper).resetTaskForOutboxReplay(1L);
    }

    @Test
    void secondAdminCannotClaimSameOutbox() {
        AiDeadLetterMapper mapper = mock(AiDeadLetterMapper.class);
        AiDeadLetterStateService service = new AiDeadLetterStateService(mapper);
        MqOutboxPO outbox = MqOutboxPO.builder().id(1L).versionId(3).build();
        when(mapper.replayDeadOutbox(1L, 3)).thenReturn(0);

        assertThatThrownBy(() -> service.replayDeadOutbox(outbox))
                .isInstanceOf(ConflictException.class);
    }
}
