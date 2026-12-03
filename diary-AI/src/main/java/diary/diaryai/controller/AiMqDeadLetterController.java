package diary.diaryai.controller;

import diary.common.auth.CurrentUser;
import diary.common.entity.mq.vo.MqDeadLetterPageVO;
import diary.common.entity.mq.vo.MqDeadLetterReplayVO;
import diary.common.enums.mq.DeadLetterSourceEnum;
import diary.common.result.ApiResponse;
import diary.config.logconfig.OperLog;
import diary.diaryai.service.AiDeadLetterQueryService;
import diary.diaryai.service.AiDeadLetterReplayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai/sys/mq/dead-letters")
public class AiMqDeadLetterController {
    private final AiDeadLetterQueryService queryService;
    private final AiDeadLetterReplayService replayService;
    private final CurrentUser currentUser;

    @OperLog(module = "AI死信治理", description = "查询AI死信", operationType = "SELECT", saveResult = false)
    @GetMapping
    public ApiResponse<MqDeadLetterPageVO> query(
            @RequestParam(defaultValue = "BROKER_DLQ") DeadLetterSourceEnum source,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        currentUser.getUser();
        return ApiResponse.success(queryService.query(source, status, pageNum, pageSize));
    }

    @OperLog(module = "AI死信治理", description = "人工重放AI死信", operationType = "UPDATE", saveResult = true)
    @PostMapping("/{source}/{id}/replay")
    public ApiResponse<MqDeadLetterReplayVO> replay(
            @PathVariable DeadLetterSourceEnum source, @PathVariable Long id) {
        return ApiResponse.success(replayService.replay(source, id, currentUser.getUser()));
    }
}
