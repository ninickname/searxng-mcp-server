# SearXNG MCP Server

A Spring Boot-based MCP (Model Context Protocol) server that provides **local web search capabilities** using SearXNG search engine.

## 🌟 Features

- **🔒 No API Keys Required** - Completely local setup with no external dependencies
- **🛡️ Privacy-First** - All searches run locally through SearXNG
- **🔌 MCP Protocol Compatible** - Works with Claude Desktop and other MCP clients
- **🐳 Docker Ready** - Easy deployment with Docker Compose

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.6+
- Docker & Docker Compose

### 1. Build and Start
```bash
# Build the application
mvn clean package

# Start services (SearXNG + MCP Server)
docker-compose up -d
```

### 2. Verify Setup
```bash
# Check SearXNG (should return HTML page)
curl http://localhost:9100

# Check MCP Server (should return {"status":"UP"})
curl http://localhost:9101/mcp/health

# Test with MCP Inspector (recommended)
npx @modelcontextprotocol/inspector
```

💡 **Pro Tip**: Use the [MCP Inspector](https://github.com/modelcontextprotocol/inspector) to test and debug your MCP server. It's an awesome tool that provides a visual interface to interact with MCP servers!

### 3. Connect MCP Clients
The server uses **STREAMABLE (SSE) protocol**. Configure your MCP client accordingly:

**Note**: This server uses Spring AI MCP with SSE transport. Standard HTTP MCP clients may need additional configuration or use SSE-compatible endpoints.

## 🔧 Available MCP Tools

### `web_search`
Search the web using your local SearXNG instance.

**Parameters:**
- `query` (string, required) - The search query
- `max_results` (integer, optional) - Maximum results to return (default: 10)

**Example:**
```bash
curl -X POST http://localhost:9101/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "web_search",
      "arguments": {
        "query": "spring boot tutorial",
        "max_results": 5
      }
    },
    "id": "1"
  }'
```

## 🏗️ Architecture

```
┌─────────────────┐         ┌──────────────────────────┐
│   MCP Client    │ ------> │  MCP Server              │
│  (e.g. Claude)  │  HTTP   │  (Port 9101)             │
└─────────────────┘         │  Spring Boot + Spring AI │
                            └──────────────────────────┘
                                       |
                                       | http://searxng:8080
                                       | (Docker network)
                                       v
                            ┌──────────────────────────┐
                            │    SearXNG               │
                            │    (Port 9100)           │
                            │    Local Search Engine   │
                            └──────────────────────────┘
```

### Components
- **MCP Server**: Spring Boot application implementing MCP protocol using Spring AI MCP framework
  - Listens on `0.0.0.0:9101` inside container, mapped to host `localhost:9101`
  - Uses STREAMABLE (SSE) protocol for MCP communication
  - Communicates with SearXNG via Docker service name `searxng:8080`
- **SearXNG**: Local search engine for privacy-respecting web searches
  - Runs on port 9100 (host) mapped from container port 8080
- **Docker Compose**: Orchestrates both services with proper networking

## 🛠️ Development

### Running Tests
```bash
mvn test
```

### Development Mode
```bash
# Run MCP server in development
mvn spring-boot:run

# Start only SearXNG for development
docker-compose up searxng -d
```

### Stop Services
```bash
docker-compose down
```

## 📁 Project Structure

```
├── src/main/java/com/example/searxngmcp/
│   ├── SearXNGMcpServerApplication.java    # Main Spring Boot application
│   └── service/
│       ├── WebSearchToolService.java       # @McpTool annotated search service
│       ├── SearXNGClient.java             # SearXNG HTTP client
│       └── SearchResultResponse.java       # Search result model
├── src/main/resources/
│   └── application.properties              # App configuration (ports, SearXNG URL)
├── docker-compose.yml                      # Service orchestration
├── Dockerfile                              # MCP server container
└── README.md                               # This file
```

## 🔍 Troubleshooting

| Issue | Solution |
|-------|----------|
| SearXNG not responding | Check if container is running: `docker ps` |
| Search results empty | Verify SearXNG is accessible: `curl http://localhost:9100` |
| MCP connection issues | Ensure MCP server is running: `curl http://localhost:9101/mcp/health` |

## 📄 License

This project is open source. Feel free to contribute!

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request