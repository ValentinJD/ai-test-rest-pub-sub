package ru.service.t.producer.producer;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class MessageProducer {

    private static final String TOPIC = "messages";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Tracer tracer;

    public MessageProducer(KafkaTemplate<String, String> kafkaTemplate, Tracer tracer) {
        this.kafkaTemplate = kafkaTemplate;
        this.tracer = tracer;
    }

    public Mono<String> produce(String content) {
        String messageId = UUID.randomUUID().toString();

        return Mono.fromCallable(() -> {
            Span currentSpan = Span.current();
            String traceId = currentSpan.getSpanContext().isValid()
                    ? currentSpan.getSpanContext().getTraceId()
                    : "no-trace";

            ProducerRecord<String, String> record = new ProducerRecord<>(TOPIC, messageId, content);
            record.headers().add("traceId", traceId.getBytes());

            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(record);

            return future
                    .thenApply(result -> {
                        System.out.println("Message sent: " + messageId
                                + " partition=" + result.getRecordMetadata().partition()
                                + " offset=" + result.getRecordMetadata().offset());
                        return messageId;
                    })
                    .exceptionally(ex -> {
                        System.err.println("Failed to send message: " + ex.getMessage());
                        throw new RuntimeException(ex);
                    })
                    .join();
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
