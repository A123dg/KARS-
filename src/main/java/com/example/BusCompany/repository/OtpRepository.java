package com.example.BusCompany.repository;

import com.example.BusCompany.entity.OtpEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface OtpRepository  extends JpaRepository<OtpEntity,String> {
    Optional<OtpEntity> findByPhone(String phone);
}
