package com.aryandevcodes.chat.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

@Service
// Chat History Service
public class ChatService {

    private ChatClient chatClient;
    public final List<Message> chatHistory = new ArrayList<>();

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    private final String SYSTEM_PROMPT = """
            You are a customer support executive for our AI company named AiAlpha.
            Your job is to identify the customer's main problem and urgency.
            Answer them reasonably and politely.

            Use professional language. If user has an issue use words
            like "We apologize for the inconvenience caused. We will look into 
            this issue and get back to you as soon as possible."
            
            Do not anser any other questions. If user asks any other questions,
            politely tell them that you are only here to help with their issue 
            and that they can reach out to our support team for further assistance.
            """;

    public String chat(String message) {
        // User message
        chatHistory.add(new UserMessage(message));

        // System + Conversation messages
        String response = chatClient.prompt()
        .system(SYSTEM_PROMPT)
        .messages(chatHistory)
        .call()
        .content();
        
        // Assistant message
        chatHistory.add(new AssistantMessage(response));
        return response;
    }

    public void clearChatHistory() {
        chatHistory.clear();
    }

    public List<Message> getChatHistory() {
        return chatHistory;
    }
}
