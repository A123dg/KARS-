package com.example.BusCompany.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatistics {
    private Long totalUsers;
    private Long totalTrips;
    private Long totalBookings;
    private BigDecimal totalRevenue;
}
