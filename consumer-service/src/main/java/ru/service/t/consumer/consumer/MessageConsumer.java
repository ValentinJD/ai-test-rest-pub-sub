package ru.service.t.consumer.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(MessageConsumer.class);
    private static final String TOPIC = "messages";

    @KafkaListener(topics = TOPIC, groupId = "consumer-group")
    public void consume(String value, org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record) {
        log.info("Received message: key={}, value={}, partition={}, offset={}",
                record.key(),
                record.value(),
                record.partition(),
                record.offset());

        processMessage(record.key(), record.value());
    }

    private void processMessage(String key, String value) {
        log.info("Processing message [{}]: {}", key, value);
        // Add business logic here
    }
}
