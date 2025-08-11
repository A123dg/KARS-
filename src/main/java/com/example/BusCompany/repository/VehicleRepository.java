package com.example.BusCompany.repository;

import com.example.BusCompany.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    boolean existsByLicensePlate(String licensePlate);

    Vehicle findByVehicleId(String vehicleId);

    List<Vehicle> findByVehicleType(String vehicleType);

    List<Vehicle> findByState(Vehicle.State state);

    Vehicle findByLicensePlate(String licensePlate);
}
