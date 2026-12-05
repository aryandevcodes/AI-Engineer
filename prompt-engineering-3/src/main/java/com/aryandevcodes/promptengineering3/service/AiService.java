package com.aryandevcodes.promptengineering3.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.aryandevcodes.promptengineering3.entity.FeedbackAnalysis;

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
                                                                // .param("____", ____) replace the placeholders with
                                                                // the actual values
                                                                .param("count", count)
                                                                .param("technology", technology)
                                                                .param("experienceLevel", experienceLevel))
                                .call()
                                .content();
        }

        public FeedbackAnalysis analysis(String feedback) {
                return chatClient.prompt()
                                .system("""
                                                You are a customer feedback analyzer.

                                                Classify feedback into:
                                                POSITIVE, NEGATIVE, NEUTRAL.

                                                Keep the explanation short and concise.
                                                """)
                                .user(feedback)
                                .call()
                                // The .entity(FeedbackAnalysis.class) method asks Spring AI
                                // to convert the model's response into your Java type.
                                .entity(FeedbackAnalysis.class);
        }

}
