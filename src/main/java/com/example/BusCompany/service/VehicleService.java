package com.example.BusCompany.service;

import com.example.BusCompany.entity.Vehicle;
import com.example.BusCompany.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VehicleService {
    
    private final VehicleRepository vehicleRepository;

    public Vehicle createVehicle(Vehicle vehicle) {
    if(vehicle.getLicensePlate() == null) {
        throw new RuntimeException("Vehicle license plate cannot be null");
    }
    if(vehicle.getVehicleType() == null) {
        throw new RuntimeException("Vehicle type cannot be null");
    }
    if(vehicle.getSeat() == null) {
        throw new RuntimeException("Seat number cannot be null");
    }
    if(vehicleRepository.existsByLicensePlate(vehicle.getLicensePlate()))
    {
        throw new RuntimeException("License plate already exists");
    }
    if(vehicle.getState() == null) {
        throw new RuntimeException("Vehicle state cannot be null");
    }
    log.info("Creating successfully");
    return vehicleRepository.save(vehicle);

    }
    @Transactional
    public Vehicle getVehicleById(String vehicleId) {
        log.info("Getting vehicle by id: {}", vehicleId);
        return vehicleRepository.findByVehicleId(vehicleId);
    }
    @Transactional
    public List<Vehicle> getAllVehicles() {
        log.info("Getting all vehicles");
        return vehicleRepository.findAll();
    }
    @Transactional
    public List<Vehicle> getVehiclesByType(String vehicleType) {
        log.info("Getting vehicles by type: {}", vehicleType);
        return vehicleRepository.findByVehicleType(vehicleType);
    }
    @Transactional
    public List<Vehicle> getVehicleByState(Vehicle.State state) {
        log.info("Getting vehicles by state: {}", state);
        return vehicleRepository.findByState(state);
    }
    @Transactional
    public Vehicle getVehicleByLicensePlate(String licensePlate) {
        log.info("Getting vehicle by license plate: {}", licensePlate);
        return vehicleRepository.findByLicensePlate(licensePlate);
    }
    public Vehicle updateVehicle(String vehicleId, Vehicle vehicleDetails) {
        log.info("Updating vehicle with ID: {}", vehicleId);
        Vehicle existingVehicle = vehicleRepository.findByVehicleId(vehicleId);
        if(existingVehicle == null) {
            throw new RuntimeException("Vehicle not found");
        }
    if(vehicleDetails.getLicensePlate() != null) {
        existingVehicle.setLicensePlate(vehicleDetails.getLicensePlate());
    }
    if(vehicleDetails.getState() != null) {
        existingVehicle.setState(vehicleDetails.getState());
    }
    log.info("Updating vehicle with ID: {} successfully", vehicleId);
    return vehicleRepository.save(existingVehicle);
    }

}

    
