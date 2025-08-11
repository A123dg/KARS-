package com.example.BusCompany.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DriverStatistics {
    private String driverId;
    private String driverName;
    private long totalTrips;
    private long completedTrips;
    private long cancelledTrips;
    private double completionRate;
}
