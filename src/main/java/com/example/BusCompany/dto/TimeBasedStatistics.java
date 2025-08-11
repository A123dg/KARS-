package com.example.BusCompany.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TimeBasedStatistics {
    private long totalBookings;
    private long totalTrips;
    private long completedTrips;
    private long cancelledTrips;
    private BigDecimal totalRevenue;
}
