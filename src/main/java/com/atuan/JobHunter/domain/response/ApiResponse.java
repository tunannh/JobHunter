package com.atuan.JobHunter.domain.response;

import lombok.*;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class ApiResponse<T> {
    private boolean success;
    private LocalDateTime timestamp;
    private int statusCode;
    private Object message;
    private T data;
    private String error;

    public static <T> ApiResponse<T> success(T data, String message, int statusCode) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .statusCode(statusCode)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String message, int statusCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .statusCode(statusCode)
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

}
