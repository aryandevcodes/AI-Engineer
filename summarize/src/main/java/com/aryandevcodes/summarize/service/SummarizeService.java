package com.aryandevcodes.summarize.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class SummarizeService {

    private ChatClient chatClient;

    public SummarizeService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String summarize(String request) {
        String output = chatClient
                .prompt()
                .user("Summarize the support ticket in 3 line")
                .call()
                .content();

        return output;
    }
}
