package com.example.BusCompany.service;

import com.example.BusCompany.entity.Driver;
import com.example.BusCompany.repository.DriverRepository;
import com.example.BusCompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;

    //Create new driver
    @Transactional
    public Driver createDriver(Driver driver){

            log.info("Tạo tài xế mới: {}",driver.getUser().getName());

    // Validate dữ liệu tài xế
    validateDriverData(driver);

    // Kiểm tra license number đã tồn tại chưa
            if(driverRepository.findByUser_Phone(driver.getUser().getPhone())!=null )

    {
        throw new RuntimeException("This license number " + driver.getLicenseNumber() + " was exists");
    }

    Driver savedDriver = driverRepository.save(driver);
            log.info("Driver was create successfully with phone number: {}",savedDriver.getUser().getPhone());
            return savedDriver;

}

    @Transactional
    public List<Driver> getDriversByStatus(Driver.DriverStatus driverStatus){
        log.info("Get driver by driver status: {}",driverStatus);
        return driverRepository.findByDriverStatus(driverStatus);
    }
    //Get all drivers
    @Transactional
    public List<Driver> getAllDrivers(){
        log.info("Get all drivers");
        return driverRepository.findAll();
    }
    @Transactional
    //get driver by id
    public Driver getDriverByDriverId(String id){
        log.info("Get driver by id: {}",id);
        return driverRepository.findByDriverId(id);
    }
    @Transactional
    public Driver updateDriver(String driverId,Driver driverDetails){
        log.info("Update driver by ID:{}",driverId);
        Driver existingDriver = getDriverByDriverId(driverId);
        if(driverDetails.getUser().getName() != null)
        {
            existingDriver.getUser().setName(driverDetails.getUser().getName());
        }
        if(driverDetails.getLicenseNumber() != null)
        {
            existingDriver.setLicenseNumber(driverDetails.getLicenseNumber());

        }
        if(driverDetails.getDriverStatus() != null)
        {
            existingDriver.setDriverStatus(driverDetails.getDriverStatus());
        }
        Driver updatedDriver= driverRepository.save(existingDriver);
        log.info("Driver was update successfully with ID: {}",driverId);
        return updatedDriver;
    }
    @Transactional
    public void deleteDriver(String driverId){
        log.info("Delete driver by ID:{}",driverId);
        Driver driver = getDriverByDriverId(driverId);
        driverRepository.deleteByDriverId(driver);
        log.info("Delete driver successfully");
    }
//Validate Driver Data
    private void validateDriverData(Driver driver) {
        if (driver.getUser().getName() == null || driver.getUser().getName().trim().isEmpty()) {
            throw new RuntimeException("Driver name is null or empty");
        }

        if (driver.getLicenseNumber() == null || driver.getLicenseNumber().trim().isEmpty()) {
            throw new RuntimeException("License is not null or empty");
        }

        if (driver.getDriverStatus() == null ) {
            throw new RuntimeException("Trạng thái tài xế là bắt buộc");
        }
    }


}