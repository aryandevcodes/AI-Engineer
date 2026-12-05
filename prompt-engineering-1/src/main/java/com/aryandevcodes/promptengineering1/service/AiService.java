package com.aryandevcodes.promptengineering1.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    private final ChatClient chatClient;

    public AiService(ChatClient client) {
        this.chatClient = client;
    }

    public String ask(String query) {
        return chatClient
                .prompt()
                .user(query)
                .call()
                .content();
    }

}
