package ru.service.t.rest.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.service.t.rest.dto.MessageRequest;
import ru.service.t.rest.dto.MessageResponse;
import ru.service.t.rest.service.MessageService;

@Slf4j
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public Mono<MessageResponse> sendMessage(@RequestBody MessageRequest request,
                                             HttpHeaders headers) {
        if (!headers.isEmpty()) {
          log.info("Request ID: {}",  headers.getOrEmpty("trace-Id"));
        }
        return messageService.send(request);
    }

    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("REST service is healthy");
    }
}
