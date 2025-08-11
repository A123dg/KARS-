package com.example.BusCompany.dto.request;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TripSearchRequest {
    private Integer seat;
    private String pickupLocation;
    private String arrivalLocation;
    private LocalDate departureDate;
    private LocalTime departureTime;
}
