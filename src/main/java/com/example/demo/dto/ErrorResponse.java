package com.example.demo.dto;

import java.util.List;

public class ErrorResponse {
    private final int status;
    private final String message;
    private final List<FieldErrorDetail> errors;
    private final String timestamp;

    public ErrorResponse(int status, String message, List<FieldErrorDetail> errors, String timestamp) {
        this.status = status;
        this.message = message;
        this.errors = errors;
        this.timestamp = timestamp;
    }

    public int getStatus() { return status; }
    public String getMessage() { return message; }
    public List<FieldErrorDetail> getErrors() { return errors; }
    public String getTimestamp() { return timestamp; }
}

