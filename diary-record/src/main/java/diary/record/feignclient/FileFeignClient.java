package diary.record.feignclient;

import diary.common.result.ApiResponse;
import diary.common.entity.file.dto.ImageReferenceBindDTO;
import diary.config.feignconfig.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "diary-file", path = "/file", configuration = FeignClientConfig.class)
public interface FileFeignClient {
    @PostMapping("/references/bind")
    ApiResponse<Integer> bindImageReferences(
            @RequestHeader("X-Auth-User-Id") Long userId,
            @RequestBody ImageReferenceBindDTO request
    );

    @PostMapping("/references/unbind-delete")
    ApiResponse<Integer> unbindDeleteImageReferences(
            @RequestHeader("X-Auth-User-Id") Long userId,
            @RequestBody ImageReferenceBindDTO request
    );
}
