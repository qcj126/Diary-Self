package diary.diaryai.service;

import diary.common.exception.ConflictException;
import diary.diaryai.entity.mq.po.MqOutboxPO;
import diary.diaryai.mapper.AiDeadLetterMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** AI Outbox DEAD 重放涉及 Outbox 与任务两张表，必须在同一事务中恢复。 */
@Service
@RequiredArgsConstructor
public class AiDeadLetterStateService {
    private final AiDeadLetterMapper deadLetterMapper;

    @Transactional(rollbackFor = Exception.class)
    public void replayDeadOutbox(MqOutboxPO outbox) {
        if (deadLetterMapper.replayDeadOutbox(outbox.getId(), outbox.getVersionId()) != 1) {
            throw new ConflictException("该Outbox已被另一位管理员处理，请刷新列表");
        }
        // 只有任务派发类事件且任务确实处于DEAD_LETTER时才恢复任务；终态通知事件不会改任务状态。
        deadLetterMapper.resetTaskForOutboxReplay(outbox.getId());
    }
}
