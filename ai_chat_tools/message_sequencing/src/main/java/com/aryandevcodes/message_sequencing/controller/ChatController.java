package com.aryandevcodes.message_sequencing.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import com.aryandevcodes.message_sequencing.service.ChatService;

import reactor.core.publisher.Flux;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody String message) {
        return chatService.streamResponse(message);
    }
}