package com.example.BusCompany.dto.request;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    private String phone;
    private String password;
    private String otp;
}
