package com.aryandevcodes.ai_chat_tools.ai_tools;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class NewsRoom {
    private final JsonMapper jsonMapper;
    private final RestClient client;

    public NewsRoom(RestClient.Builder restClient, JsonMapper jsonMapper) {
        this.client = restClient
                .baseUrl("https://www.hindustantimes.com")
                .build();
        this.jsonMapper = jsonMapper;
    }

    @Tool(description = "Get recent India news articles matching a topic")
    public String getNews(
            @ToolParam(description = "Topic to look for in the India news headlines")
            String topic) {
        try {
            String rss = client.get()
                    .uri("/feeds/rss/india-news/rssfeed.xml")
                    .retrieve()
                    .body(String.class);

            if (rss == null || rss.isBlank()) {
                return "[]";
            }

            SyndFeed feed = new SyndFeedInput().build(
                    new XmlReader(new ByteArrayInputStream(
                            rss.getBytes(StandardCharsets.UTF_8))));

            String searchTerm = topic == null
                    ? ""
                    : topic.trim().toLowerCase(Locale.ROOT);

            List<Map<String, String>> articles = feed.getEntries().stream()
                    .filter(entry -> searchTerm.isEmpty()
                            || articleText(entry).toLowerCase(Locale.ROOT)
                                    .contains(searchTerm))
                    .limit(3)
                    .map(entry -> Map.of(
                            "title", valueOrEmpty(entry.getTitle()),
                            "link", valueOrEmpty(entry.getLink()),
                            "publishedAt", entry.getPublishedDate() == null
                                    ? "" : entry.getPublishedDate().toInstant().toString(),
                            "description", truncate(descriptionOf(entry), 250)))
                    .toList();

            return jsonMapper.writeValueAsString(articles);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not fetch or parse the news RSS feed", e);
        }
    }

    private static String articleText(SyndEntry entry) {
        return valueOrEmpty(entry.getTitle()) + " " + descriptionOf(entry);
    }

    private static String descriptionOf(SyndEntry entry) {
        return entry.getDescription() == null
                ? ""
                : valueOrEmpty(entry.getDescription().getValue());
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String truncate(String value, int maxLength) {
        return value.length() <= maxLength
                ? value
                : value.substring(0, maxLength);
    }
}
