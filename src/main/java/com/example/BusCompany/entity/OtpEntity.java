package com.example.BusCompany.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name="otp")
public class OtpEntity {
    @Id
    private String phone;

    private String code;

    @Column(name="create_at")
    private LocalDateTime createAt;

}
