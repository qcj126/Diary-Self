package diary.file.metrics;

import diary.file.mapper.FileDeadLetterMapper;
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
public class FileDeadLetterMetrics {
    private final FileDeadLetterMapper mapper;
    private final AtomicLong pendingDlq = new AtomicLong();
    private final AtomicLong deadOutbox = new AtomicLong();

    public FileDeadLetterMetrics(FileDeadLetterMapper mapper, MeterRegistry registry) {
        this.mapper = mapper;
        Gauge.builder("diary.file.mq.dead.letter.pending.count", pendingDlq, AtomicLong::get)
                .description("Pending diary-file Broker DLQ records").register(registry);
        Gauge.builder("diary.file.mq.outbox.dead.count", deadOutbox, AtomicLong::get)
                .description("DEAD diary-file outbox records").register(registry);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        refresh();
    }

    @Scheduled(fixedDelayString = "${diary.file.dead-letter.metrics-interval-ms:15000}")
    public void refresh() {
        try {
            pendingDlq.set(mapper.countPendingDlq());
            deadOutbox.set(mapper.countDeadOutbox());
        } catch (RuntimeException exception) {
            log.warn("刷新diary-file死信指标失败，保留上一次快照", exception);
        }
    }
}
