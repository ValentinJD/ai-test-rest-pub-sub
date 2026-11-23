package ru.service.t.rest.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.service.t.rest.dto.MessageRequest;
import ru.service.t.rest.dto.MessageResponse;

import java.time.Instant;
import java.util.UUID;

@Service
public class MessageService {

    private static final String TOPIC = "messages";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public MessageService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public Mono<MessageResponse> send(MessageRequest request) {
        String messageId = UUID.randomUUID().toString();
        return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, messageId, request.content()))
                .then(Mono.just(new MessageResponse(messageId, "SENT", Instant.now().toString())));
    }
}
