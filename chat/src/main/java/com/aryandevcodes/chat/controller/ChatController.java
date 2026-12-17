package com.aryandevcodes.chat.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aryandevcodes.chat.service.ChatService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public ResponseEntity<String> getSummarize(@RequestParam String request) {
        return ResponseEntity.ok(chatService.chat(request));
    }

    @GetMapping("/clear")
    public ResponseEntity<String> clearChatHistory() {
        chatService.clearChatHistory();
        return ResponseEntity.ok("Chat history cleared.");
    }

    @GetMapping("/history")
    public ResponseEntity<?> getChatHistory() {
        return ResponseEntity.ok(chatService.getChatHistory());
    }
    

}
