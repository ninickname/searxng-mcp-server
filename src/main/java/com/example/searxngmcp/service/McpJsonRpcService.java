package com.example.searxngmcp.service;

import com.googlecode.jsonrpc4j.JsonRpcMethod;
import com.googlecode.jsonrpc4j.JsonRpcParam;
import com.googlecode.jsonrpc4j.JsonRpcService;

import java.util.Map;

@JsonRpcService("/mcp")
public interface McpJsonRpcService {

    @JsonRpcMethod("initialize")
    Map<String, Object> initialize(@JsonRpcParam("protocolVersion") String protocolVersion,
                                  @JsonRpcParam("capabilities") Map<String, Object> capabilities,
                                  @JsonRpcParam("clientInfo") Map<String, Object> clientInfo);

    @JsonRpcMethod("tools/list")
    Map<String, Object> listTools();

    @JsonRpcMethod("tools/call")
    Map<String, Object> callTool(@JsonRpcParam("name") String toolName,
                                @JsonRpcParam("arguments") Map<String, Object> arguments);

    @JsonRpcMethod("health")
    Map<String, String> health();
}