package com.example.BusCompany.dto.request;

import lombok.Data;

@Data
public class AuthRequest {
    private String phone;
    private String password;
}
