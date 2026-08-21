package com.atuan.JobHunter.util.exceptionHandler;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.atuan.JobHunter.domain.response.ApiResponse;

@RestControllerAdvice
public class GlobalException {
        // Xử lý lỗi validation khi có @Valid trong request body
        @ExceptionHandler(value = { MethodArgumentNotValidException.class,
                        IdInvalidException.class,
        })
        public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
                List<String> errorMessage = ex.getBindingResult().getFieldErrors().stream()
                                .map(error -> error.getDefaultMessage())
                                .collect(Collectors.toList());

                ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                                .success(false)
                                .message(errorMessage.size() > 1 ? errorMessage : errorMessage.get(0))
                                .statusCode(HttpStatus.BAD_REQUEST.value())
                                .timestamp(LocalDateTime.now())
                                .error(ex.getBody().getDetail())
                                .build();

                return ResponseEntity.badRequest().body(apiResponse);
        }

        // Lỗi không tồn tại người dùng, sai tài khoản hoặc mật khẩu, tham số ko match
        // (long >< string)
        @ExceptionHandler(value = {
                        UsernameNotFoundException.class,
                        BadCredentialsException.class,
                        MethodArgumentTypeMismatchException.class,
                        EmailAlreadyExistsException.class,
                        IllegalArgumentException.class,
        })
        public ResponseEntity<ApiResponse<Void>> handleUserAuthenticationException(Exception ex) {
                ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                                .success(false)
                                .error(ex.toString())
                                .statusCode(HttpStatus.BAD_REQUEST.value())
                                .timestamp(LocalDateTime.now())
                                .message(ex.getMessage())
                                .build();
                return ResponseEntity.badRequest().body(apiResponse);
        }

        @ExceptionHandler(value = {
                        NoResourceFoundException.class,
                        NotExistsException.class
        })
        public ResponseEntity<ApiResponse<Void>> handleNotFound(Exception ex) {
                ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                                .success(false)
                                .error(ex.toString())
                                .statusCode(HttpStatus.NOT_FOUND.value())
                                .timestamp(LocalDateTime.now())
                                .message(ex.getMessage())
                                .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse);
        }

}
