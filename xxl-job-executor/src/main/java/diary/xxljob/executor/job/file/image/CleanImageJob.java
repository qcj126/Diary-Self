package diary.xxljob.executor.job.file.image;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import diary.common.result.ApiResponse;
import diary.xxljob.executor.feignclient.ImageFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CleanImageJob {
    private final ImageFeignClient imageFeignClient;

    @XxlJob("CleanImageJob")
    public void imageJob() {
        ApiResponse<Integer> response = imageFeignClient.cleanImage();
        Integer actualInsertCnt = response.getData();
        XxlJobHelper.log("本次插入条数：{}", actualInsertCnt);
    }
}