package diary.xxljob.executor.feignclient;

import diary.common.result.ApiResponse;
import diary.config.feignconfig.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "diary-file", path = "/file", configuration = FeignClientConfig.class)
public interface ImageFeignClient {
    @PostMapping("/cleanImage")
    ApiResponse<Integer> cleanImage();
}
