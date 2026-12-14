package diary.common.exception;

import lombok.Getter;

/**
 * 上游服务限流、网关异常或暂时不可用；调用方可在稍后使用相同幂等键再次提交。
 */
@Getter
public class RemoteUnavailableException extends RuntimeException {
    private final String methodKey;
    private final int upstreamStatus;

    public RemoteUnavailableException(String methodKey, int upstreamStatus) {
        super("远程服务暂不可用, method=" + methodKey + ", status=" + upstreamStatus);
        this.methodKey = methodKey;
        this.upstreamStatus = upstreamStatus;
    }
}
