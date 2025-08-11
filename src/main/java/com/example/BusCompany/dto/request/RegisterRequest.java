package com.example.BusCompany.dto.request;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String sex;
    private String phone;
    private String password;
    private String role; // DRIVER, PASSENGER, MANAGER
}