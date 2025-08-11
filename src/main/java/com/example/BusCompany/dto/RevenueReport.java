package com.example.BusCompany.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
public class RevenueReport {
    private BigDecimal totalRevenue;
    private BigDecimal averageRevenuePerBooking;
    private Map<String, BigDecimal> dailyRevenue;
    private long totalPaidBookings;
}
