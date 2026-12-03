package diary.diaryai.mapper;

import diary.common.entity.mq.po.MqDeadLetterRecordPO;
import diary.diaryai.entity.mq.po.MqOutboxPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiDeadLetterMapper {
    int insertDlqRecord(MqDeadLetterRecordPO record);

    List<MqDeadLetterRecordPO> selectDlqRecords(
            @Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    long countDlqRecords(@Param("status") String status);

    MqDeadLetterRecordPO selectDlqRecordById(@Param("id") Long id);

    int claimDlqReplay(@Param("id") Long id, @Param("versionId") Integer versionId);

    int markDlqReplayed(@Param("id") Long id, @Param("replayedMessageId") String replayedMessageId);

    int resetDlqReplay(@Param("id") Long id, @Param("lastError") String lastError);

    List<MqOutboxPO> selectDeadOutbox(@Param("offset") int offset, @Param("limit") int limit);

    long countDeadOutbox();

    MqOutboxPO selectDeadOutboxById(@Param("id") Long id);

    int replayDeadOutbox(@Param("id") Long id, @Param("versionId") Integer versionId);

    int resetTaskForOutboxReplay(@Param("outboxId") Long outboxId);

    long countPendingDlq();
}
