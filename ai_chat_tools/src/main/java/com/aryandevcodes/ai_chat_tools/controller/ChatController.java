package com.aryandevcodes.ai_chat_tools.controller;

import com.aryandevcodes.ai_chat_tools.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return new ChatResponse(chatService.chat(request.message()));
    }

    public record ChatRequest(String message) {}
    public record ChatResponse(String response) {}
}
