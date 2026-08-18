package com.atuan.JobHunter.util;

import java.time.LocalDateTime;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.atuan.JobHunter.domain.response.ApiResponse;
import com.atuan.JobHunter.util.annotation.ApiMessage;

import jakarta.servlet.http.HttpServletResponse;

@RestControllerAdvice
public class FormatApiResponse implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {

        // lấy ra status code của response hiện tại
        if (body instanceof String) {
            return body;
        }
        HttpServletResponse servletResponse = ((ServletServerHttpResponse) response).getServletResponse();
        int status = servletResponse.getStatus();

        ApiResponse<Object> apiResponse = new ApiResponse<Object>();
        apiResponse.setStatusCode(status);

        if (status >= 400) {
            return body;
        } else {
            ApiMessage apiMesage = returnType.getMethodAnnotation(ApiMessage.class);
            String message = apiMesage != null ? apiMesage.value() : "Thành công";
            apiResponse.setData(body);
            apiResponse.setSuccess(true);
            apiResponse.setMessage(message);
            apiResponse.setTimestamp(LocalDateTime.now());
        }

        // Đóng gói tự động dữ liệu trả về thành cấu trúc ApiResponse chuẩn
        return apiResponse;
    }
}
