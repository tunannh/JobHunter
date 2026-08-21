package com.atuan.JobHunter.config;

import java.util.Arrays;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.atuan.JobHunter.util.JwtUtil;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.util.Base64;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfiguration {
    @Value("${jwt.base64-secret}")
    private String jwtSecret;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            CustomAuthenticationEntryPoint customAuthenticationEntryPoint) throws Exception {

        String[] whitelistedEndpoints = {
                "/", "/auth/login", "/auth/refresh_token", "/storage/**", "/companies/**", "/jobs/**"
        };
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(whitelistedEndpoints).permitAll()
                        .anyRequest().authenticated())
                // .anyRequest().permitAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(customAuthenticationEntryPoint))

                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(customAuthenticationEntryPoint) // Lỗi 401
                        .accessDeniedHandler(new BearerTokenAccessDeniedHandler()) // Lỗi 403
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable());
        return http.build();
    }

    public SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtSecret).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JwtUtil.JWT_ALGORITHM.getName());
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        // Cấu hình JwtEncoder với secret key
        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(getSecretKey())
                .macAlgorithm(JwtUtil.JWT_ALGORITHM)
                .build();
        return token -> {
            try {
                return jwtDecoder.decode(token);
            } catch (Exception e) {
                throw e;
            }
        };
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        // 1. Tạo bộ chuyển đổi cấu trúc quyền hạn GrantedAuthorities từ JWT
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

        // Đổi tên trường (Claim) mà Spring sẽ quét để lấy quyền hạn.
        // Ở câu trước bạn lưu danh sách quyền vào trường "auth", nên ở đây ta điền là
        // "auth"
        grantedAuthoritiesConverter.setAuthoritiesClaimName("permission");

        // Định nghĩa tiền tố đứng trước quyền hạn (Mặc định của Spring là SCOPE_, ta
        // chuyển về rỗng "" hoặc ROLE_)
        // Nếu trong DB của bạn chuỗi lưu sẵn chữ "ROLE_ADMIN", hãy gán là ""
        // Nếu trong DB chỉ lưu chữ "ADMIN", bạn gán là "ROLE_" để khớp với cấu trúc
        // hasRole()
        grantedAuthoritiesConverter.setAuthorityPrefix("");

        // 2. Tích hợp bộ cấu hình trên vào bộ Converter tổng của Authentication
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);

        return jwtAuthenticationConverter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Cho phép các địa chỉ Frontend nào được phép gọi API (Tuyệt đối không dùng "*"
        // nếu truyền Cookie/Token)
        configuration.setAllowedOrigins(
                Arrays.asList("http://localhost:3000", "http://localhost:4173", "http://localhost:5173"));

        // Cho phép các phương thức HTTP nào
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Cho phép gửi kèm các Header nào lên Backend (Authorization để truyền JWT,
        // Content-Type...)
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "x-no-retry"));

        // Cho phép Frontend gửi kèm thông tin định danh như Cookie hoặc thông tin xác
        // thực tự động
        configuration.setAllowCredentials(true);

        // Thời gian trình duyệt được phép lưu cấu hình CORS này lại (Cache) mà không
        // cần hỏi lại (tính bằng giây)
        configuration.setMaxAge(3600L);

        // Áp dụng cấu hình CORS này cho toàn bộ các đường dẫn API trong hệ thống
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
