package diary.diaryai.controller;

import diary.common.auth.CurrentUser;
import diary.common.result.ApiResponse;
import diary.config.logconfig.OperLog;
import diary.diaryai.entity.ai.dto.LoveRecordSentimentSubmitDTO;
import diary.diaryai.entity.ai.vo.AiSentimentTaskResultVo;
import diary.diaryai.entity.ai.vo.AiTaskStatusVo;
import diary.diaryai.entity.ai.vo.AiTaskSubmitVo;
import diary.diaryai.entity.ai.vo.AiTaskSummaryVo;
import diary.diaryai.enums.aienum.AiTaskStatusEnum;
import diary.diaryai.service.AiTaskQueryService;
import diary.diaryai.service.AiTaskSentimentApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
public class DiaryAIController {
    private final AiTaskSentimentApplicationService aiTaskSentimentApplicationService;
    private final AiTaskQueryService aiTaskQueryService;
    private final CurrentUser currentUser;

    @OperLog(module = "AI", description = "提交AI恋爱记录情感分析任务", operationType = "INSERT", saveParams = false, saveResult = false)
    @PostMapping("/sentiment/task/love-record-analyze")
    public ResponseEntity<ApiResponse<AiTaskSubmitVo>> submitLoveRecordSentimentAnalyze(
            @RequestBody LoveRecordSentimentSubmitDTO request) {
        AiTaskSubmitVo submitted = aiTaskSentimentApplicationService
                .submitLoveRecordSentimentAnalyze(request, currentUser.getUser());
        return ResponseEntity.accepted()
                .location(URI.create("/ai/sentiment/tasks/" + submitted.getTaskId()))
                .body(ApiResponse.success(submitted));
    }

    @OperLog(module = "AI", description = "获取AI恋爱记录情感分析任务状态", operationType = "SELECT", saveParams = true, saveResult = true)
    @GetMapping("/sentiment/tasks/{taskId}")
    public ResponseEntity<ApiResponse<AiTaskStatusVo>> loveRecordSentimentStatus(@PathVariable Long taskId) {
        return ResponseEntity.ok(ApiResponse.success(
                aiTaskQueryService.getLoveRecordSentimentTaskStatus(taskId, currentUser.getUser())));
    }

    @OperLog(module = "AI", description = "获取AI恋爱记录情感分析任务结果", operationType = "SELECT", saveParams = true, saveResult = false)
    @GetMapping("/sentiment/tasks/{taskId}/result")
    public ResponseEntity<ApiResponse<AiSentimentTaskResultVo>> loveRecordSentimentResult(@PathVariable Long taskId) {
        AiSentimentTaskResultVo result = aiTaskQueryService
                .getLoveRecordSentimentTaskResult(taskId, currentUser.getUser());
        HttpStatus status = AiTaskStatusEnum.valueOf(result.getStatus()).isTerminal()
                ? HttpStatus.OK
                : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(ApiResponse.success(result));
    }

    @OperLog(module = "AI", description = "查看恋爱分析任务列表", operationType = "SELECT", saveParams = true, saveResult = false)
    @GetMapping("/tasks/query/list")
    public ApiResponse<List<AiTaskSummaryVo>> list(
            @RequestParam(required = false) String taskStatus,
            @RequestParam(required = false) String title,
            @RequestParam(required = false, defaultValue = "50") Integer pageSize,
            @RequestParam(required = false, defaultValue = "0") Integer pageNum) {
        return ApiResponse.success(aiTaskQueryService.getAiTaskSummaryList(
                currentUser.getUser(), taskStatus, 2, title, pageSize, pageNum));
    }
}
