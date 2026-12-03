package diary.file.controller;

import diary.common.auth.CurrentUser;
import diary.common.entity.mq.vo.MqDeadLetterPageVO;
import diary.common.entity.mq.vo.MqDeadLetterReplayVO;
import diary.common.enums.mq.DeadLetterSourceEnum;
import diary.common.result.ApiResponse;
import diary.config.logconfig.OperLog;
import diary.file.service.mq.FileDeadLetterQueryService;
import diary.file.service.mq.FileDeadLetterReplayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/file/sys/mq/dead-letters")
public class FileMqDeadLetterController {
    private final FileDeadLetterQueryService queryService;
    private final FileDeadLetterReplayService replayService;
    private final CurrentUser currentUser;

    @OperLog(module = "文件死信治理", description = "查询文件死信", operationType = "SELECT", saveResult = false)
    @GetMapping
    public ApiResponse<MqDeadLetterPageVO> query(
            @RequestParam(defaultValue = "BROKER_DLQ") DeadLetterSourceEnum source,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        currentUser.getUser();
        return ApiResponse.success(queryService.query(source, status, pageNum, pageSize));
    }

    @OperLog(module = "文件死信治理", description = "人工重放文件死信", operationType = "UPDATE", saveResult = true)
    @PostMapping("/{source}/{id}/replay")
    public ApiResponse<MqDeadLetterReplayVO> replay(
            @PathVariable DeadLetterSourceEnum source, @PathVariable Long id) {
        return ApiResponse.success(replayService.replay(source, id, currentUser.getUser()));
    }
}
