package ru.service.t.consumer.consumer;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class MessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(MessageConsumer.class);
    private static final String TOPIC = "messages";

    private final Tracer tracer;

    public MessageConsumer(Tracer tracer) {
        this.tracer = tracer;
    }

    @KafkaListener(topics = TOPIC, groupId = "consumer-group")
    public void consume(String value, org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record) {
        // Extract trace context from Kafka headers
        String traceId = null;
        if (record.headers() != null) {
            for (var header : record.headers()) {
                if ("traceId".equals(header.key())) {
                    traceId = new String((byte[]) header.value(), StandardCharsets.UTF_8);
                    break;
                }
            }
        }

        log.info("Received message: key={}, value={}, partition={}, offset={}, traceId={}",
                record.key(),
                record.value(),
                record.partition(),
                record.offset(),
                traceId);

        // Create a span for message processing
        Span span = tracer.spanBuilder("process-message").startSpan();
        try (var scope = span.makeCurrent()) {
            processMessage(record.key(), record.value());
            span.setAttribute("message.key", record.key());
            span.setStatus(StatusCode.OK);
        } finally {
            span.end();
        }
    }

    private void processMessage(String key, String value) {
        log.info("Processing message [{}]: {}", key, value);
        // Add business logic here
    }
}
