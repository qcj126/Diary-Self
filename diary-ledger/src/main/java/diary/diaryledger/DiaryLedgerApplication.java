package diary.diaryledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"diary.diaryledger", "diary.common", "diary.config", "diary.utils"})
@EnableFeignClients(basePackages = "diary.diaryledger.feignclient")
public class DiaryLedgerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiaryLedgerApplication.class, args);
    }

}
