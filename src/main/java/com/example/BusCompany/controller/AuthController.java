package com.example.BusCompany.controller;

import com.example.BusCompany.dto.request.*;
import com.example.BusCompany.dto.response.IntrospectResponse;
import com.example.BusCompany.entity.User;
import com.example.BusCompany.service.AuthenticationService;
import com.example.BusCompany.service.OtpService;
import com.example.BusCompany.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationService authenticationService;
    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final OtpService otpService;


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        User user = userService.findByPhone(request.getPhone());
        log.info("User tìm được: {}", user);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Số điện thoại hoặc mật khẩu không đúng"));
        }

        try {
            String token = authenticationService.generateToken(user); // truyền cả user nếu bạn dùng claims
            return ResponseEntity.ok(Map.of("accessToken", token));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Đăng nhập thất bại"));
        }
    }


    @PostMapping("/introspect")
    public ResponseEntity<IntrospectResponse> introspect(@RequestBody IntrospectRequest request) {
        IntrospectResponse response = authenticationService.introspect(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Đăng ký: Tạo tài khoản mới
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userService.findByPhone(request.getPhone()) != null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Số điện thoại đã được đăng ký"));
        }

        User user = new User();
        user.setName(request.getName());
        user.setSex(request.getSex());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword()); // mã hóa password
        user.setRole(User.Role.valueOf(request.getRole().toUpperCase()));

        User created = userService.createUser(user);
        return ResponseEntity.ok(Map.of(
                "message", "Đăng ký thành công",
                "userId", created.getUserId()
        ));
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        otpService.sendOtp(request.getPhone());
        return ResponseEntity.ok("Otp send");
    }
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.ok("Reset password successful");
    }

}
