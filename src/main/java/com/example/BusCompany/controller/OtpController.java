package com.example.BusCompany.controller;

import com.example.BusCompany.dto.request.OtpRequest;
import com.example.BusCompany.dto.request.VerifyRequest;
import com.example.BusCompany.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/otp")
public class OtpController {
    private final OtpService  otpService;

    @PostMapping("/send")
    public ResponseEntity<?> sendOtp(@RequestBody OtpRequest request)
    {
        try {
            otpService.sendOtp(request.getPhone());
            return ResponseEntity.ok("OTP sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("OTP send failed: " + e.getMessage());
        }
    }
    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyRequest request)
    {
        boolean isValid = otpService.verifyOtp(request.getPhone(), request.getCode());
        if (isValid) {
            return ResponseEntity.ok("OTP verified successfully");

        }
        else {
            return ResponseEntity.badRequest().body("The OTP code is invalid or has expired.");
        }
    }
}
