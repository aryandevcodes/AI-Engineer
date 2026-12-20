package com.aryandevcodes.message_sequencing.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

/*
    Flux represents a reactive stream of 0-to-N asynchronous elements in Java and is central to Spring AI's streaming LLM responses. ⁠

    LLM Streaming: ChatClient.stream().content() returns a Flux&lt;String&gt;, emitting tokens as they arrive instead of waiting for the full response. ⁠
    Rich Metadata: Flux&lt;ChatResponse&gt; via .chatResponse() adds token usage, rate-limit info alongside content.
    WebFlux Endpoints: Controllers return Flux with text/event-stream content type to push Server-Sent Events to clients. ⁠
*/
@Service

public class ChatService {
    private ChatClient chatClient;

    List<Message> history = new ArrayList<>();
    public ChatService(ChatClient.Builder  builder){
        this.chatClient = builder.build();
    }

    private String SYSTEM_PROMPT = "You are a helpful assistant that answers questions in funny ways.";
    
    public Flux<String> streamResponse(String message){
        history.add(new UserMessage(message));

        StringBuilder fullResponse = new StringBuilder();

        // SYSTEM  + Conversation History 
        Flux<String> response = chatClient.prompt()
        .system(SYSTEM_PROMPT)
        .messages(history)
        .stream()
        .content()
        
        .doOnNext(token -> {
            fullResponse.append(token);
        })
        
        .doOnComplete(()-> {
            history.add(new AssistantMessage(fullResponse.toString()));
        });
        return response;
    }
}
