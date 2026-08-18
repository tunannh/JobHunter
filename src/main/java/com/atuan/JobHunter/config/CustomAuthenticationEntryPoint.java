package com.atuan.JobHunter.config;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.atuan.JobHunter.domain.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper;

    public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException, ServletException {

        // 1. Cấu hình Header cho Response trả về dạng JSON và mã HTTP là 401
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // 2. Xác định câu thông báo lỗi chi tiết dựa trên lỗi thực tế của Spring
        // Security
        String errorMessage = "Token không hợp lệ hoặc đã hết hạn!";

        // Bạn có thể lấy lý do cụ thể từ request attribute nếu Spring gán vào
        if (request.getAttribute("jakarta.servlet.error.exception") != null) {
            Throwable throwable = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
            errorMessage = throwable.getMessage();
        } else if (authException.getMessage() != null) {
            errorMessage = authException.getMessage();
        }

        // 3. Sử dụng cấu trúc ApiResponse chuẩn của bạn để đóng gói lỗi
        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .success(false)
                .message("Token không hợp lệ hoặc đã hết hạn!")
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .error(errorMessage)
                .timestamp(LocalDateTime.now())
                .build();

        // 4. Biến Object thành chuỗi JSON và ghi thẳng vào cổng xuất (Response
        // OutputStream)
        // objectMapper.registerModule(new
        // com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        // response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
        objectMapper.writeValue(response.getWriter(), apiResponse);
    }

}
