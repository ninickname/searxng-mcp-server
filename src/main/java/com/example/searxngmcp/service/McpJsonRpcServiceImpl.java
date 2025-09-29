package com.example.searxngmcp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class McpJsonRpcServiceImpl implements McpJsonRpcService {

    private static final Logger logger = LoggerFactory.getLogger(McpJsonRpcServiceImpl.class);

    private final McpToolService mcpToolService;

    public McpJsonRpcServiceImpl(McpToolService mcpToolService) {
        this.mcpToolService = mcpToolService;
    }

    @Override
    public Map<String, Object> initialize(String protocolVersion, Map<String, Object> capabilities, Map<String, Object> clientInfo) {
        logger.debug("Initialize called with protocolVersion: {}, capabilities: {}, clientInfo: {}",
                    protocolVersion, capabilities, clientInfo);

        return Map.of(
            "protocolVersion", "2024-11-05",
            "capabilities", Map.of(
                "tools", Map.of()
            ),
            "serverInfo", Map.of(
                "name", "searxng-mcp-server",
                "version", "1.0.0"
            )
        );
    }

    @Override
    public Map<String, Object> listTools() {
        logger.debug("List tools called");
        return Map.of("tools", mcpToolService.getAvailableTools());
    }

    @Override
    public Map<String, Object> callTool(String toolName, Map<String, Object> arguments) {
        logger.debug("Call tool: {} with arguments: {}", toolName, arguments);

        try {
            Object result = mcpToolService.executeTool(toolName, arguments).block();
            return Map.of("content", result);
        } catch (Exception e) {
            logger.error("Tool execution failed for tool: {}", toolName, e);
            throw new RuntimeException("Tool execution failed: " + e.getMessage());
        }
    }

    @Override
    public Map<String, String> health() {
        logger.debug("Health check called");
        return Map.of("status", "UP");
    }
}