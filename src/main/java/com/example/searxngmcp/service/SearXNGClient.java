package com.example.searxngmcp.service;

import com.example.searxngmcp.model.SearchResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class SearXNGClient {

    private static final Logger logger = LoggerFactory.getLogger(SearXNGClient.class);

    private final WebClient webClient;
    private final String searxngUrl;
    private final ObjectMapper objectMapper;
    private final Duration timeout;

    public SearXNGClient(@Value("${searxng.url}") String searxngUrl,
                        @Value("${searxng.timeout:30000}") int timeoutMs,
                        ObjectMapper objectMapper) {
        this.searxngUrl = searxngUrl;
        this.objectMapper = objectMapper;
        this.timeout = Duration.ofMillis(timeoutMs);
        this.webClient = WebClient.builder()
                .baseUrl(searxngUrl)
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }

    public Mono<List<SearchResult>> search(String query, int maxResults) {
        String searchUrl = UriComponentsBuilder.fromUriString("/search")
                .queryParam("q", query)
                .queryParam("format", "json")
                .queryParam("pageno", "1")
                .build()
                .toUriString();

        return webClient.get()
                .uri(searchUrl)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(timeout)
                .map(json -> parseJsonResults(json, maxResults))
                .onErrorReturn(new ArrayList<>());
    }

    private List<SearchResult> parseJsonResults(String json, int maxResults) {
        List<SearchResult> results = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode resultsArray = root.get("results");

            if (resultsArray != null && resultsArray.isArray()) {
                int count = 0;
                for (JsonNode resultNode : resultsArray) {
                    if (count >= maxResults) break;

                    String title = getJsonString(resultNode, "title");
                    String url = getJsonString(resultNode, "url");
                    String content = getJsonString(resultNode, "content");

                    // Try alternative field names if content is null
                    if (content == null) {
                        content = getJsonString(resultNode, "snippet");
                    }
                    if (content == null) {
                        content = getJsonString(resultNode, "description");
                    }
                    if (content == null) {
                        content = ""; // Use empty string if no description available
                    }

                    if (title != null && url != null) {
                        results.add(new SearchResult(title, url, content));
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error parsing JSON results: {}", e.getMessage());
            logger.debug("Raw JSON: {}", json);
        }

        logger.debug("Requested max results: {}, Found results: {}", maxResults, results.size());

        return results;
    }

    private String getJsonString(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        return field != null && !field.isNull() ? field.asText() : null;
    }
}