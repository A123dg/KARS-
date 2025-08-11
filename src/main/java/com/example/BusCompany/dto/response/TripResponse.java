package com.example.BusCompany.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TripResponse {
    private String tripId;
    private String departureLocation;
    private String arrivalLocation;
    private LocalDate departureTime;
    private LocalDate arrivalTime;
    private BigDecimal price;
    private Integer availableSeats;
    private Integer seat;
    private String vehicleType;
    private String driverName;
    private String driverStatus;
    private String tripStatus;

}
