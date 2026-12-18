package com.aryandevcodes.ai_chat_tools.ai_tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WeatherTool {

    private final RestClient client;
    private final String apiKey;

    public WeatherTool(
            RestClient.Builder restClient,
            @Value("${weather.api.key}") String apiKey) {
        this.client = restClient
                .baseUrl("https://api.weatherapi.com/v1")
                .build();
        this.apiKey = apiKey;
    }

    @Tool(description = "Get current weather for a city")
    public String currentWeather(
            @ToolParam(description = "The city for which to retrieve weather information")
            String city) {
        return client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/current.json")
                        .queryParam("key", apiKey)
                        .queryParam("q", city)
                        .build())
                .retrieve()
                .body(String.class);
    }
}
