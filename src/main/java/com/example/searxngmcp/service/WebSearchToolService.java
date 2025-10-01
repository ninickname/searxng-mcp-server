package com.example.searxngmcp.service;

import com.fasterxml.jackson.databind.util.JSONPObject;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Service
public class WebSearchToolService {
    private final WebClient webClient;

    private final Duration timeout;

    public WebSearchToolService(@Value("${searxng.url}") String searxngUrl, @Value("${searxng.timeout:30000}") int timeoutMs) {
        this.timeout = Duration.ofMillis(timeoutMs);
        this.webClient = WebClient.builder().baseUrl(searxngUrl).codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024)).build();
    }

    @McpTool(name = "web_search", description = "Search the web using SearXNG local search engine. Returns a list of search results with title, URL, and description.")
    public SearxngResponse webSearch(
            @McpToolParam(description = "The Search Query " ) String query,
            @McpToolParam(description = "the page of the results") Integer page) {
        if (page == null || page < 1) {
            page = 1;
        }
        String searchUrl = UriComponentsBuilder
                .fromUriString("/search").queryParam("q", query)
                .queryParam("format", "json")
                .queryParam("pageno", page)
                .build().toUriString();
        WebClient.ResponseSpec retrieve = webClient.get()
                .uri(searchUrl)
                .retrieve();
        SearxngResponse responseMono = retrieve
                .bodyToMono(SearxngResponse.class)
                .timeout(timeout).block();

        return responseMono;
    }

    public record SearxngResponse(
            String query,
            List<SearxngResult> results,
            List<String> suggestions
    ) {
    }

    public record SearxngResult(
            String url,
            String title,
            String content,
            String engine,
            Double score
    ) {
    }

}