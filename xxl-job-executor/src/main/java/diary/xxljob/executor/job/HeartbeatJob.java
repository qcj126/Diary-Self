package diary.xxljob.executor.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class HeartbeatJob {

    @XxlJob("heartbeatJob")
    public void heartbeatJob() {
        String message = "XXL-JOB executor is alive at " + Instant.now();
        XxlJobHelper.log(message);
    }
}
