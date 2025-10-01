package com.example.searxngmcp.service;

import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebSearchToolService {

    private final SearXNGClient searxngClient;

    public WebSearchToolService(SearXNGClient searxngClient) {
        this.searxngClient = searxngClient;
    }

    @McpTool(name = "web_search", description = "Search the web using SearXNG local search engine. Returns a list of search results with title, URL, and description.")
    public WebSearchResponse webSearch(
            @McpToolParam(description = "The Search Query ") String query, @McpToolParam(description = "amount of results to get from the search engine") Integer maxResults) {
        if (maxResults == null) {
            maxResults = 10;
        }

        List<SearchResultResponse> results = searxngClient.search(query, maxResults).block();

        if (results == null || results.isEmpty()) {
            return new WebSearchResponse(query, List.of(), 0, maxResults, "no_results_found");
        }

        return new WebSearchResponse(query, results, results.size(), maxResults, "success");
    }

    public record WebSearchResponse(String query, List<SearchResultResponse> results, int totalResults, int maxResults,
                                    String status) {
    }
}