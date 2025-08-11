package com.example.BusCompany.util;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.text.ParseException;
import java.util.Date;

import java.util.Map;

public class JwtUtil {

    // Phiên bản 4 tham số: với custom claims
    public static String generateToken(String subject, String secret, long durationMillis, Map<String, Object> customClaims) throws JOSEException {
        JWSSigner signer = new MACSigner(secret);
        Date now = new Date();
        Date exp = new Date(now.getTime() + durationMillis);

        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder()
                .subject(subject)
                .issueTime(now)
                .expirationTime(exp);

        if (customClaims != null) {
            customClaims.forEach(builder::claim);
        }

        JWTClaimsSet claimsSet = builder.build();

        SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                claimsSet
        );
        signedJWT.sign(signer);
        return signedJWT.serialize();
    }

    // Giữ lại phiên bản 3 tham số cũ
    public static String generateToken(String subject, String secret, long durationMillis) throws JOSEException {
        return generateToken(subject, secret, durationMillis, null);
    }

    public static boolean validateToken(String token, String secret) throws JOSEException, ParseException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWSVerifier verifier = new MACVerifier(secret);
        boolean valid = signedJWT.verify(verifier);
        Date exp = signedJWT.getJWTClaimsSet().getExpirationTime();
        return valid && exp.after(new Date());
    }

    public static SignedJWT parse(String token) throws ParseException {
        return SignedJWT.parse(token);
    }
}
