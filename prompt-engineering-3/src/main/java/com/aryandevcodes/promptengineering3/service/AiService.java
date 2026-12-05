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

                                                Return a sentiment, a distinct topic category, and a short explanation.
                                                Sentiment must be POSITIVE, NEGATIVE, or NEUTRAL.
                                                Infer the category from the main topic of the feedback. Choose a
                                                concise, relevant category label yourself; examples include
                                                PERFORMANCE, STABILITY, USABILITY, FEATURES, CUSTOMER_SUPPORT,
                                                and PRICING, but this list is not exhaustive. Do not use a
                                                sentiment label as the category.

                                                Example:
                                                Feedback: "The application is very slow and crashes frequently."
                                                Sentiment: NEGATIVE
                                                Category: PERFORMANCE
                                                Explanation: The user reports slow performance and frequent crashes.

                                                Use the example as guidance, then infer the most relevant topic
                                                category for each new piece of feedback.
                                                Keep the explanation short.
                                                """)
                                .user(feedback)
                                .call()
                                // The .entity(FeedbackAnalysis.class) method asks Spring AI
                                // to convert the model's response into your Java type.
                                .entity(FeedbackAnalysis.class);
        }

}
