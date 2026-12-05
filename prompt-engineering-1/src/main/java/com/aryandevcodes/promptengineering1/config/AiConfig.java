package com.aryandevcodes.promptengineering1.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultSystem( // default system instructions
                """
                        You are an experienced Java developer.
                        Explain concepts clearly with practical example if needed.
                        """).build(); // create reusable client
    }
}
