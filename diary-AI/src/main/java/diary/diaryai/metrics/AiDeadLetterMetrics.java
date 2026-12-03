package diary.diaryai.metrics;

import diary.diaryai.mapper.AiDeadLetterMapper;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class AiDeadLetterMetrics {
    private final AiDeadLetterMapper mapper;
    private final AtomicLong pendingDlq = new AtomicLong();

    public AiDeadLetterMetrics(AiDeadLetterMapper mapper, MeterRegistry registry) {
        this.mapper = mapper;
        Gauge.builder("diary.ai.mq.dead.letter.pending.count", pendingDlq, AtomicLong::get)
                .description("Pending diary-AI Broker DLQ records").register(registry);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        refresh();
    }

    @Scheduled(fixedDelayString = "${diary.ai.dead-letter.metrics-interval-ms:15000}")
    public void refresh() {
        try {
            pendingDlq.set(mapper.countPendingDlq());
        } catch (RuntimeException exception) {
            log.warn("刷新diary-AI DLQ指标失败，保留上一次快照", exception);
        }
    }
}
