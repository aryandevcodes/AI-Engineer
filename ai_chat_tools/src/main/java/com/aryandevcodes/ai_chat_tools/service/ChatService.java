package com.aryandevcodes.ai_chat_tools.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import com.aryandevcodes.ai_chat_tools.ai_tools.ArithmeticTool;
import com.aryandevcodes.ai_chat_tools.ai_tools.CurrencyExchangeTool;
import com.aryandevcodes.ai_chat_tools.ai_tools.NewsRoom;
import com.aryandevcodes.ai_chat_tools.ai_tools.WeatherTool;

import org.springframework.ai.chat.messages.Message;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {
    private final ArithmeticTool calculatorTool;
    private final WeatherTool weatherTool;
    private final CurrencyExchangeTool currencyExchangeTool;
    private final NewsRoom room;

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClient,
            ArithmeticTool calculatorTool,
            WeatherTool weatherTool,
            CurrencyExchangeTool currencyConverterTool,
            NewsRoom room) {
        this.chatClient = chatClient.build();
        this.calculatorTool = calculatorTool;
        this.weatherTool = weatherTool;
        this.currencyExchangeTool = currencyConverterTool;
        this.room = room;
    }

    private final List<Message> history = new ArrayList<>();
    private static final String SYSTEM_PROMPT = """
        You are a helpful assistant with access to tools.

        Follow these rules:
        1. Reply in the same language as the user.
        2. Use the calculator tool for every arithmetic calculation, including simple ones.
        3. Use the weather tool for weather questions.
        4. Use the news tool for news questions. Base news answers only on articles returned by that tool.
        5. For news requests, give a concise heading, then a numbered list. For each article include its title, source if provided, publication date if provided, and a brief summary based only on the returned article data. Include a link if one is provided.
        6. Do not invent or infer article details, dates, sources, current times, or links. If the tool returns no matching articles or fails, say that news could not be retrieved.
        7. Use the currency converter for exchange-rate or currency-conversion questions. Clearly distinguish a rate from a converted amount.
        8. You may use multiple tools when needed.
        9. After using a tool, summarize its result clearly and concisely. If no tool result supports an answer, say you don't know rather than guessing.
        """;


    public String chat(String message) {
        history.add(new UserMessage(message));

        String response = chatClient
                .prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .tools(calculatorTool, weatherTool, room, currencyExchangeTool)
                .call()
                .content();

        history.add(new AssistantMessage(response));
        return response;
    }

}
