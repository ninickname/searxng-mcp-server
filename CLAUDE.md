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
    - `page` (integer, optional): Page number for pagination (default: 1)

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

# Access MCP Inspector UI (included in docker-compose)
# Open in browser: http://localhost:6274
# Connection settings:
#   - URL: http://mcp-server:9101/mcp
#   - Transport Type: Streamable HTTP
#   - Connection Type: Via Proxy

# Test MCP web search functionality via curl
curl -X POST http://localhost:9101/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "web_search",
      "arguments": {
        "query": "test query",
        "page": 1
      }
    },
    "id": "1"
  }'
```

**Note**: The [MCP Inspector](https://github.com/modelcontextprotocol/inspector) is an **optional tool** included in the Docker Compose setup for convenience. It provides faster indication of server status and available features through a web-based UI. Access it at `http://localhost:6274` after running `docker-compose up -d`. For more details: https://github.com/modelcontextprotocol/inspector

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
   # Open http://localhost:6274 in browser for MCP Inspector
   ```

3. **Test with MCP Inspector**: Open `http://localhost:6274` and connect to `http://mcp-server:9101/mcp` using Streamable HTTP transport

4. **Configure Claude Desktop** with the JSON above

## Troubleshooting

1. **SearXNG not responding**: Check if SearXNG container is running on port 9100
2. **Search results empty**: Verify SearXNG is properly configured and accessible
3. **MCP connection issues**: Ensure the MCP server is running on port 9101

## Architecture Overview

This is a Spring Boot application that implements an MCP (Model Context Protocol) server providing local web search capabilities through SearXNG.

### Key Components

- **SearXNGMcpServerApplication** (`src/main/java/com/example/searxngmcp/SearXNGMcpServerApplication.java`): Main Spring Boot application with auto-configured MCP server
- **WebSearchToolService** (`src/main/java/com/example/searxngmcp/service/WebSearchToolService.java`): Service with `@McpTool` annotated methods for web search functionality. Contains embedded WebClient for SearXNG communication and record classes for response models (SearxngResponse, SearxngResult)

### Service Architecture

The application runs as three Docker services:
- **SearXNG**: Local search engine running on port 9100 (host) mapped from container port 8080
- **MCP Server**: Spring Boot application running on port 9101 (host) mapped from container port 9101
  - The MCP server listens on `0.0.0.0:9101` inside the container to accept external connections
  - Container-to-container communication: MCP Server connects to SearXNG via `http://searxng:8080` (Docker service name)
- **MCP Inspector** (Optional): Web-based UI for quick testing and debugging of the MCP server
  - Inspector UI available at `http://localhost:6274`
  - Proxy server on port 6277
  - Authentication disabled by default (`DANGEROUSLY_OMIT_AUTH=true`)
  - Connect to MCP server using URL: `http://mcp-server:9101/mcp` with transport type: `Streamable HTTP`
  - Provides faster indication of server status and available features
  - More info: https://github.com/modelcontextprotocol/inspector

### MCP Protocol Implementation

The server uses **Spring AI MCP framework** with STREAMABLE (SSE) protocol:
- Protocol: `STREAMABLE` (Server-Sent Events based)
- Auto-discovers tools via `@McpTool` annotations
- Implements standard MCP methods:
  - `initialize`: Protocol handshake and capability negotiation
  - `tools/list`: Returns available tools (currently just `web_search`)
  - `tools/call`: Executes the specified tool with given arguments

### Configuration

- **Application config**: `src/main/resources/application.properties`
- **Server settings**:
  - `server.port=9101` - MCP server port
  - `server.address=0.0.0.0` - Listen on all interfaces (required for Docker)
- **SearXNG settings**:
  - `searxng.url` - Configurable via `SEARXNG_URL` env var (default: `http://localhost:9100`)
  - `searxng.timeout=30000` - Request timeout in milliseconds
- **MCP settings**:
  - `spring.ai.mcp.server.protocol=STREAMABLE` - Uses SSE-based transport
  - `spring.ai.mcp.server.name=searxng-mcp-server`
  - `spring.ai.mcp.server.version=1.0.0`

### JSON Parsing and Response Model

WebSearchToolService uses WebClient's reactive bodyToMono to automatically deserialize SearXNG JSON responses into Java records:
- `SearxngResponse` - Contains query, results list, and suggestions
- `SearxngResult` - Contains url, title, content, engine, and score for each search result
The WebClient is configured with a 1MB max in-memory buffer size for handling larger JSON responses.

### Error Handling

- WebClient calls include timeout configuration (30 seconds default)
- Blocking synchronous calls with `.block()` on reactive Mono responses
- MCP protocol errors are returned as proper JSON-RPC error responses
- Health check endpoint available at `/mcp/health`

### Dependencies

Core dependencies from `pom.xml`:

- **Spring Boot 3.2.0** (`spring-boot-starter-parent`) - Base framework
- **Java 21** - Required Java version
- **Spring AI MCP Server 1.1.0-M2** (`spring-ai-starter-mcp-server-webmvc`) - MCP server implementation with SSE transport
- **MCP Annotations 0.4.1** (`mcp-annotations` from springaicommunity) - Provides `@McpTool` and `@McpToolParam` annotations for declarative tool definitions
- **Spring WebFlux** (`spring-webflux`) - Provides reactive `WebClient` for HTTP communication with SearXNG
- **Spring Boot Actuator** (`spring-boot-starter-actuator`) - Health check endpoints at `/mcp/health`

### Dockerfile Details

Multi-stage build:
1. **Builder stage**: Uses `maven:3.9.8-eclipse-temurin-21` to compile the project
   - Caches dependencies with `mvn dependency:go-offline`
   - Builds with `mvn clean package -DskipTests`
2. **Runtime stage**: Uses `openjdk:21-jdk-slim` for minimal footprint
   - Copies built JAR: `sear-xng-mcp-server-1.0.0.jar`
   - Exposes port 9101
   - Entry point: `java -jar app.jar`