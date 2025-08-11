package com.example.BusCompany.service;

import com.example.BusCompany.dto.request.IntrospectRequest;
import com.example.BusCompany.dto.response.IntrospectResponse;
import com.example.BusCompany.entity.User;
import com.example.BusCompany.repository.InvalidatedTokenRepository;
import com.example.BusCompany.repository.UserRepository;
import com.example.BusCompany.util.JwtUtil;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
    UserRepository userRepository;
    InvalidatedTokenRepository invalidatedTokenRepository;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALIDATION_DURATION;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long REFRESHABLE_DURATION;

    public IntrospectResponse introspect(IntrospectRequest request) {
        var token = request.getToken();
        boolean isValid = true;
        try {
            verifyToken(token, false);
        } catch (Exception e) {
            isValid = false;
        }
        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    public SignedJWT verifyToken(String token, boolean isRefreshable) throws Exception {
        if (token == null || token.isBlank()) throw new RuntimeException("Token is missing");
        if (!JwtUtil.validateToken(token, SIGNER_KEY)) throw new RuntimeException("Token invalid or expired");
        // Có thể kiểm tra thêm refreshable nếu cần
        return JwtUtil.parse(token);
    }

    // Thêm hàm tạo token nếu cần
    public String generateToken(User user) throws Exception {
        return JwtUtil.generateToken(user.getPhone(), SIGNER_KEY, VALIDATION_DURATION, Map.of(
                "userId", user.getUserId(),
                "role", user.getRole().name()
        ));
    }

    public String extractPhone(String token) {
        try {
            SignedJWT jwt = JwtUtil.parse(token);
            return jwt.getJWTClaimsSet().getSubject(); // subject là phone
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isTokenValid(String token, User user) {
        try {
            if (!JwtUtil.validateToken(token, SIGNER_KEY)) return false;
            String phone = extractPhone(token);
            return phone != null && phone.equals(user.getPhone());
        } catch (Exception e) {
            return false;
        }
    }
}