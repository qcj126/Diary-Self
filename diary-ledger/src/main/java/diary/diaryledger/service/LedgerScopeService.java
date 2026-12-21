package diary.diaryledger.service;

import diary.common.auth.CurrentUser;
import diary.common.exception.CustomException;
import diary.diaryledger.feignclient.LedgerLoveFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

/** 各接口复用此处的情侣身份校验，避免客户端指定其他情侣的账本。 */
@Service
@RequiredArgsConstructor
public class LedgerScopeService {
    private final CurrentUser currentUser;
    private final LedgerLoveFeignClient loveFeignClient;

    public Long coupleId() {
        Long userId = currentUser.getUser();
        var response = loveFeignClient.queryCouple(userId, Map.of("ownerUserId", userId, "status", 1));
        if (response == null || response.getCode() != 200 || response.getData() == null) {
            throw new CustomException("请先绑定有效的情侣关系");
        }
        var couple = response.getData();
        if (couple.path("status").asInt() != 1 || couple.path("id").asLong() <= 0
                || (couple.path("ownerUserId").asLong() != userId
                && couple.path("partnerUserId").asLong() != userId)) {
            throw new CustomException("无权访问该共同账本");
        }
        return couple.path("id").asLong();
    }
}
