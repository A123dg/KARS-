package com.example.BusCompany.repository;

import com.example.BusCompany.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver,String> {
     boolean existsByUser_Phone(String phone);
        Driver findByUser_Phone(String phone);

    List<Driver> findByDriverStatus(Driver.DriverStatus driverStatus);


    Driver findByDriverId(String id);

    void deleteByDriverId(Driver driver);

    Optional<Driver> findFirstByDriverStatus(Driver.DriverStatus driverStatus);
}
