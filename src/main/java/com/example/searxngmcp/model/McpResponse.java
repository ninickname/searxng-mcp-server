package com.example.searxngmcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class McpResponse<T> {
    @JsonProperty("jsonrpc")
    private String jsonrpc = "2.0";

    private T result;
    private McpError error;
    private String id;

    public McpResponse() {}

    public McpResponse(T result, String id) {
        this.result = result;
        this.id = id;
    }

    public McpResponse(McpError error, String id) {
        this.error = error;
        this.id = id;
    }

    public String getJsonrpc() { return jsonrpc; }
    public void setJsonrpc(String jsonrpc) { this.jsonrpc = jsonrpc; }

    public T getResult() { return result; }
    public void setResult(T result) { this.result = result; }

    public McpError getError() { return error; }
    public void setError(McpError error) { this.error = error; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public static class McpError {
        private int code;
        private String message;
        private Object data;

        public McpError() {}

        public McpError(int code, String message) {
            this.code = code;
            this.message = message;
        }

        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}