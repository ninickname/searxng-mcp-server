package com.example.searxngmcp;

import com.example.searxngmcp.service.WebSearchToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SearXNGMcpServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(SearXNGMcpServerApplication.class, args);
    }
}