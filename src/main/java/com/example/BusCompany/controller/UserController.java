package com.example.BusCompany.controller;

import com.example.BusCompany.dto.request.UpdateUserRequest;
import com.example.BusCompany.entity.User;
import com.example.BusCompany.mapper.UserMapper;
import com.example.BusCompany.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserMapper userMapper;
    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(userMapper.toProfile(user));
    }
    @PutMapping("update")
    public ResponseEntity<?> updateUser(@AuthenticationPrincipal User user,
                                        @RequestBody UpdateUserRequest updateUserRequest) {
       user =userService.updateUser(user.getUserId(), updateUserRequest);
        return ResponseEntity.ok(user);
    }
}