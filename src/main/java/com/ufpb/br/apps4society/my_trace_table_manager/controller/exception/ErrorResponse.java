package com.ufpb.br.apps4society.my_trace_table_manager.controller.exception;

import java.time.Instant;

public class ErrorResponse {
    private Instant timestamp;
    private Integer code;
    private String message;
    private String path;

    public ErrorResponse() {}

    public ErrorResponse(Instant timestamp, Integer code, String message, String path) {
        this.timestamp = timestamp;
        this.code = code;
        this.message = message;
        this.path = path;
    }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}
