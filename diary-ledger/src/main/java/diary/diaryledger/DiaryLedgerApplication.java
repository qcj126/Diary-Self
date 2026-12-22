package diary.diaryledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"diary.diaryledger", "diary.common", "diary.config", "diary.utils"})
public class DiaryLedgerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiaryLedgerApplication.class, args);
    }
}
