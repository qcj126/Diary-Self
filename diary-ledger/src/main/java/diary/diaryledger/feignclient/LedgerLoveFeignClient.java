package diary.diaryledger.feignclient;

import com.fasterxml.jackson.databind.JsonNode;
import diary.common.result.ApiResponse;
import diary.config.feignconfig.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "diary-love", configuration = FeignClientConfig.class)
public interface LedgerLoveFeignClient {
    @PostMapping("/love/query/couples")
    ApiResponse<JsonNode> queryCouple(@RequestHeader("X-Auth-User-Id") Long userId,
                                     @RequestBody Map<String, Object> query);
}
