package com.atuan.JobHunter.util;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.response.ResponseLoginDTO;
import com.nimbusds.jose.util.Base64;

@Service
public class JwtUtil {
    public static final MacAlgorithm JWT_ALGORITHM = MacAlgorithm.HS512;

    private final JwtEncoder jwtEncoder;

    public JwtUtil(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    @Value("${jwt.base64-secret}")
    private String jwtSecret;
    @Value("${jwt.access-token-validity-in-seconds}")
    private long jwtAccessTokenExpiration;
    @Value("${jwt.refresh-token-validity-in-seconds}")
    private long jwtRefreshTokenExpiration;

    // hàm sinh token dựa trên thông tin đăng nhập thành công
    public String createAccessToken(Authentication authentication, ResponseLoginDTO responseLoginDTO) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtRefreshTokenExpiration, java.time.temporal.ChronoUnit.SECONDS);

        List<String> permission = new ArrayList<>(List.of("ROLE_A, ROLE_B"));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(authentication.getName())
                .claim("user", responseLoginDTO.getDataUser())
                .claim("permission", permission)
                .build();
        JwsHeader header = JwsHeader.with(JWT_ALGORITHM).build();
        // Implementation for token creation would go here
        return this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public String createAccessTokenByEmail(String email, ResponseLoginDTO responseLoginDTO) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtRefreshTokenExpiration, java.time.temporal.ChronoUnit.SECONDS);

        List<String> permission = new ArrayList<>(List.of("ROLE_A, ROLE_B"));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(email)
                .claim("user", responseLoginDTO.getDataUser())
                .claim("permission", permission)
                .build();
        JwsHeader header = JwsHeader.with(JWT_ALGORITHM).build();
        // Implementation for token creation would go here
        return this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public String createRefreshToken(String userName, ResponseLoginDTO responseLoginDTO) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtAccessTokenExpiration, java.time.temporal.ChronoUnit.SECONDS);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(userName)
                .claim("user", responseLoginDTO.getDataUser())
                .build();
        JwsHeader header = JwsHeader.with(JWT_ALGORITHM).build();
        // Implementation for token creation would go here
        return this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public static Optional<String> getCurrentUserLogin() {
        SecurityContext context = SecurityContextHolder.getContext();
        return Optional.ofNullable(extractPrincipal(context.getAuthentication()));
    }

    public static String extractPrincipal(Authentication authentication) {
        if (authentication == null) {
            return null;
        } else if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        } else if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject();
        } else if (authentication.getPrincipal() instanceof String s) {
            return s;
        }
        return null;
    }

    public Jwt checkRefreshToken(String token) {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(getSecretKey())
                .macAlgorithm(JWT_ALGORITHM)
                .build();
        try {
            return jwtDecoder.decode(token);
        } catch (Exception e) {
            throw e;
        }
    }

    public SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtSecret).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JWT_ALGORITHM.getName());
    }
}
