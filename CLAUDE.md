# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**SearXNG MCP Server** - A Spring Boot-based MCP (Model Context Protocol) server that provides local web search capabilities using SearXNG search engine.

### Features
- **No API Keys Required**: Completely local setup
- **No External Dependencies**: All search runs locally
- **MCP Protocol Compatible**: Works with Claude Desktop and other MCP clients
- **Docker Setup**: Easy deployment with Docker Compose

### Available MCP Tools
- **web_search**: Search the web using the local SearXNG instance
  - Parameters:
    - `query` (string, required): The search query
    - `max_results` (integer, optional): Maximum number of results (default: 10)

## Common Development Commands

### Build and Run
```bash
# Build the application
mvn clean package

# Run in development mode
mvn spring-boot:run

# Run tests
mvn test

# Build Docker image
docker build -t searxng-mcp-server .

# Start with Docker Compose (includes SearXNG)
docker-compose up -d

# Stop Docker services
docker-compose down
```

### Testing and Health Checks
```bash
# Check if SearXNG is running
curl http://localhost:9100

# Check if MCP server is running
curl http://localhost:9101/mcp/health

# Test MCP web search functionality
curl -X POST http://localhost:9101/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "web_search",
      "arguments": {
        "query": "test query",
        "max_results": 5
      }
    },
    "id": "1"
  }'
```

## Claude Desktop Configuration

Add to your `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "searxng-search": {
      "type": "http",
      "url": "http://localhost:9101/mcp"
    }
  }
}
```

## Quick Setup Guide

1. **Build and start services**:
   ```bash
   mvn clean package
   docker-compose up -d
   ```

2. **Verify setup**:
   ```bash
   curl http://localhost:9100  # SearXNG
   curl http://localhost:9101/mcp/health  # MCP Server
   ```

3. **Configure Claude Desktop** with the JSON above

## Troubleshooting

1. **SearXNG not responding**: Check if SearXNG container is running on port 9100
2. **Search results empty**: Verify SearXNG is properly configured and accessible
3. **MCP connection issues**: Ensure the MCP server is running on port 9101

## Architecture Overview

This is a Spring Boot application that implements an MCP (Model Context Protocol) server providing local web search capabilities through SearXNG.

### Key Components

- **McpController** (`src/main/java/com/example/searxngmcp/controller/McpController.java`): Main REST controller handling MCP protocol requests at `/mcp` endpoint
- **McpToolService** (`src/main/java/com/example/searxngmcp/service/McpToolService.java`): Service layer that manages available MCP tools and executes the `web_search` tool
- **SearXNGClient** (`src/main/java/com/example/searxngmcp/service/SearXNGClient.java`): WebClient-based service for communicating with SearXNG search engine
- **Model Classes** (`src/main/java/com/example/searxngmcp/model/`): POJOs for MCP protocol messages and search results

### Service Architecture

The application runs as two Docker services:
- **SearXNG**: Local search engine (port 9100, mapped from container port 8080)
- **MCP Server**: Spring Boot application (port 9101, mapped from container port 8080)

### MCP Protocol Implementation

The server implements these MCP methods:
- `initialize`: Protocol handshake and capability negotiation
- `tools/list`: Returns available tools (currently just `web_search`)
- `tools/call`: Executes the specified tool with given arguments

### Configuration

- **Application config**: `src/main/resources/application.yml`
- **SearXNG URL**: Configurable via `searxng.url` property (default: http://searxng:8080)
- **Timeout**: Configurable via `searxng.timeout` property (default: 30000ms)

### JSON Parsing

SearXNGClient uses Jackson ObjectMapper to parse SearXNG JSON responses and extract search results (title, URL, content). The parsing processes the `results` array from SearXNG's JSON API.

### Error Handling

- WebClient calls include timeout and error recovery (returns empty results on failure)
- MCP protocol errors are returned as proper JSON-RPC error responses
- Health check endpoint available at `/mcp/health`