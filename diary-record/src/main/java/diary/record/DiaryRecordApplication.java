package diary.record;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@Slf4j
@EnableFeignClients(basePackages = "diary.record.feignclient")
@ComponentScan(basePackages = {"diary.common", "diary.config", "diary.utils", "diary.record"})
public class DiaryRecordApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiaryRecordApplication.class, args);
        log.info("Diary Record Service 应用已经启动成功");
    }
}
