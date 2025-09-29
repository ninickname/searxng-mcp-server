package com.example.searxngmcp.service;

import com.example.searxngmcp.model.McpTool;
import com.example.searxngmcp.model.SearchResult;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
public class McpToolService {

    private final SearXNGClient searxngClient;

    public McpToolService(SearXNGClient searxngClient) {
        this.searxngClient = searxngClient;
    }

    public List<McpTool> getAvailableTools() {
        return List.of(
            new McpTool(
                "web_search",
                "Search the web using SearXNG local search engine",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "query", Map.of(
                            "type", "string",
                            "description", "The search query"
                        ),
                        "max_results", Map.of(
                            "type", "integer",
                            "description", "Maximum number of results to return (default: 10)",
                            "default", 10
                        )
                    ),
                    "required", List.of("query")
                )
            )
        );
    }

    public Mono<Object> executeTool(String toolName, Map<String, Object> arguments) {
        switch (toolName) {
            case "web_search":
                return executeWebSearch(arguments);
            default:
                return Mono.error(new IllegalArgumentException("Unknown tool: " + toolName));
        }
    }

    private Mono<Object> executeWebSearch(Map<String, Object> arguments) {
        String query = (String) arguments.get("query");
        Integer maxResults = (Integer) arguments.getOrDefault("max_results", 10);

        if (query == null || query.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Query cannot be empty"));
        }

        return searxngClient.search(query, maxResults)
                .map(results -> formatStructuredResults(results, query, maxResults));
    }


    private Map<String, Object> formatStructuredResults(List<SearchResult> results, String query, int maxResults) {
        if (results.isEmpty()) {
            // For LangChain4j, return a simple structure
            return Map.of(
                "query", query,
                "results", List.of(),
                "totalResults", 0,
                "status", "no_results_found"
            );
        }

        // Convert SearchResult objects to LangChain4j-friendly format
        List<Map<String, Object>> langchainResults = results.stream()
                .map(result -> Map.<String, Object>of(
                    "title", result.getTitle(),
                    "url", result.getUrl(),
                    "description", result.getDescription()
                ))
                .toList();

        // Return simple JSON structure that LangChain4j can easily consume
        return Map.of(
            "query", query,
            "results", langchainResults,
            "totalResults", results.size(),
            "maxResults", maxResults,
            "status", "success"
        );
    }
}