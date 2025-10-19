package com.example.playerclasses.exception;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
public class ApiError {
    private String code;
    private String message;
    private Map<String, String> fields;
    private LocalDateTime timestamp;

    public ApiError(String code, String message, Map<String, String> fields) {
        this.code = code;
        this.message = message;
        this.fields = fields;
        this.timestamp = LocalDateTime.now();
    }
}
