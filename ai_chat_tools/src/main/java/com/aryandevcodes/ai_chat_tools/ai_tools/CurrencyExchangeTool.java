package com.aryandevcodes.ai_chat_tools.ai_tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CurrencyExchangeTool {
    private final RestClient restClient;

    public CurrencyExchangeTool(RestClient.Builder restClient) {
        this.restClient = restClient
                .baseUrl("https://api.frankfurter.dev")
                .build();
    }

    @Tool(description = "Gets the latest exchange rate between two currencies.")
    public String convert(
            @ToolParam(description = "Source currency code, such as USD")
            String fromCurrency,
            @ToolParam(description = "Target currency code, such as EUR")
            String toCurrency) {

                return restClient.get().uri("/v2/rate/{from}/{to}", fromCurrency, toCurrency)
                .retrieve()
                .body(String.class);

        }
}
