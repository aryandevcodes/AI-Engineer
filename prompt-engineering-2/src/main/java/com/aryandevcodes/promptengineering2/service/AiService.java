package com.aryandevcodes.promptengineering2.service;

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

    public String generateQuestions(
            String technology,
            String experienceLevel,
            int count) {
        return chatClient.prompt()
                .user(
                        user -> user
                                .text("""
                                        You are a technical interviewer.

                                        Generate {count} interview questions
                                        about {technology}.

                                        Candidate experience: {experienceLevel}

                                        Match the difficulty to the experience.
                                        """)
                                // .param("____", ____) replace the placeholders with the actual values
                                .param("count", count)
                                .param("technology", technology)
                                .param("experienceLevel", experienceLevel))
                .call()
                .content();
    }

}
