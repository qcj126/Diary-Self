package diary.xxljob.executor;

import diary.config.ossconfig.OssConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@EnableFeignClients(basePackages = "diary.xxljob.executor.feignclient")
public class DiaryXxlJobExecutorApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiaryXxlJobExecutorApplication.class, args);
    }
}
