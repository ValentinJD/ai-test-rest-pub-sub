package ru.service.t.rest.controller;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.service.t.rest.dto.MessageRequest;
import ru.service.t.rest.dto.MessageResponse;
import ru.service.t.rest.service.MessageService;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public Mono<MessageResponse> sendMessage(@RequestBody MessageRequest request) {
        return messageService.send(request);
    }

    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("REST service is healthy");
    }
}
