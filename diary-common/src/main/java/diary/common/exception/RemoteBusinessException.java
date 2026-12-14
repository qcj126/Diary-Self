package diary.common.exception;

import lombok.Getter;

/**
 * 上游服务确认请求无效或关联业务对象不存在，重试不会改变结果。
 */
@Getter
public class RemoteBusinessException extends RuntimeException {
    private final String methodKey;
    private final int upstreamStatus;

    public RemoteBusinessException(String methodKey, int upstreamStatus) {
        super("远程服务业务校验失败, method=" + methodKey + ", status=" + upstreamStatus);
        this.methodKey = methodKey;
        this.upstreamStatus = upstreamStatus;
    }
}
