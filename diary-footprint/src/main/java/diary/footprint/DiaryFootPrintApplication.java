package diary.footprint;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j

@SpringBootApplication
@EnableFeignClients(basePackages = "diary.footprint.feignclient")
@ComponentScan(basePackages = {"diary.common", "diary.config", "diary.utils", "diary.footprint"})
public class DiaryFootPrintApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiaryFootPrintApplication.class, args);
        log.info("Diary File Service 应用已经启动成功");
    }
}
