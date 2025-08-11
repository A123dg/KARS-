package com.example.BusCompany.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserProfileResponse {
    private String name;
    private String phone;
    private String sex;
    private String role;
}
