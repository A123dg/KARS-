package com.example.BusCompany.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VehicleStatistics {
    private String vehicleId;
    private String licensePlate;
    private String type;
    private long totalTrips;
    private long completedTrips;
    private long cancelledTrips;
    private double utilizationRate;
}
