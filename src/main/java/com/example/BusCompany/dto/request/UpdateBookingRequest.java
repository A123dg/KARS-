package com.example.BusCompany.dto.request;

import lombok.Data;

@Data
public class UpdateBookingRequest {
    private String pickupLocation;
    private String dropOffLocation;
    private Integer seatNumber;
}
