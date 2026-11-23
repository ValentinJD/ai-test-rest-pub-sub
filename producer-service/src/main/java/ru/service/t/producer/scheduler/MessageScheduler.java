package ru.service.t.producer.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.service.t.producer.producer.MessageProducer;

@Component
public class MessageScheduler {

    private static final Logger log = LoggerFactory.getLogger(MessageScheduler.class);
    private final MessageProducer messageProducer;

    public MessageScheduler(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    @Scheduled(fixedRate = 5000)
    public void scheduleMessageProduction() {
        String content = "Message generated at " + java.time.Instant.now();
        log.info("Producing message: {}", content);
        messageProducer.produce(content).subscribe(
                messageId -> log.info("Message {} produced successfully", messageId),
                error -> log.error("Failed to produce message", error)
        );
    }
}
