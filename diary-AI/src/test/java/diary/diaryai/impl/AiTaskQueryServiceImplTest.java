package diary.diaryai.impl;

import diary.common.exception.ParamIllegalException;
import diary.diaryai.entity.ai.po.AiTaskPO;
import diary.diaryai.entity.ai.vo.AiSentimentTaskResultVo;
import diary.diaryai.entity.ai.vo.AiTaskStatusVo;
import diary.diaryai.enums.aienum.AiTaskTypeEnum;
import diary.diaryai.mapper.DiaryAiMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiTaskQueryServiceImplTest {
    private static final Long USER_ID = 10001L;
    private static final Long TASK_ID = 20001L;

    @Mock
    private DiaryAiMapper diaryAiMapper;
    @InjectMocks
    private AiTaskQueryServiceImpl service;

    @Test
    void shouldReturnStatusForLoveRecordSentimentTask() {
        AiTaskPO task = AiTaskPO.builder()
                .id(TASK_ID)
                .taskType(AiTaskTypeEnum.LOVE_RECORD_SENTIMENT_ANALYSIS.name())
                .status("RUNNING")
                .build();
        when(diaryAiMapper.selectAiTaskByTaskIdAndUserId(TASK_ID, USER_ID)).thenReturn(task);

        AiTaskStatusVo result = service.getLoveRecordSentimentTaskStatus(TASK_ID, USER_ID);

        assertEquals(TASK_ID, result.getTaskId());
        assertEquals("RUNNING", result.getStatus());
    }

    @Test
    void shouldRejectNonSentimentTask() {
        AiTaskPO task = AiTaskPO.builder()
                .id(TASK_ID)
                .taskType(AiTaskTypeEnum.RECIPE_NUTRIENT_ANALYSIS.name())
                .build();
        when(diaryAiMapper.selectAiTaskByTaskIdAndUserId(TASK_ID, USER_ID)).thenReturn(task);

        assertThrows(ParamIllegalException.class,
                () -> service.getLoveRecordSentimentTaskStatus(TASK_ID, USER_ID));
    }

    @Test
    void shouldReturnPendingSentimentTaskWithoutResultFields() {
        AiTaskPO task = AiTaskPO.builder()
                .id(TASK_ID)
                .taskType(AiTaskTypeEnum.LOVE_RECORD_SENTIMENT_ANALYSIS.name())
                .build();
        AiSentimentTaskResultVo result = AiSentimentTaskResultVo.builder()
                .taskId(TASK_ID)
                .status("PENDING")
                .build();
        when(diaryAiMapper.selectAiTaskByTaskIdAndUserId(TASK_ID, USER_ID)).thenReturn(task);
        when(diaryAiMapper.selectLoveRecordSentimentTaskResult(TASK_ID, USER_ID)).thenReturn(result);

        assertEquals(result, service.getLoveRecordSentimentTaskResult(TASK_ID, USER_ID));
    }
}
