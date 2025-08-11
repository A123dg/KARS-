package com.example.BusCompany.service;

import com.example.BusCompany.entity.User;
import com.example.BusCompany.repository.UserRepository;
import com.example.BusCompany.util.JwtUtil;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final UserRepository userRepository;

    @org.springframework.beans.factory.annotation.Value("${jwt.signerKey}")
    private String SIGNER_KEY;

    @Value("${jwt.valid-duration}")
    private long VALID_DURATION;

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
            SignedJWT jwt = JwtUtil.parse(token);
            String phone = jwt.getJWTClaimsSet().getSubject();
            return phone != null && phone.equals(user.getPhone());
        } catch (Exception e) {
            return false;
        }
    }

    public String generateToken(User user) throws Exception {
        return JwtUtil.generateToken(user.getPhone(), SIGNER_KEY, VALID_DURATION, Map.of(
                "userId", user.getUserId(),
                "role", user.getRole().name()
        ));
    }
}
