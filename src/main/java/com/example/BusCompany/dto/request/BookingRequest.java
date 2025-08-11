package com.example.BusCompany.dto.request;

import lombok.Data;

@Data
public class BookingRequest {
    private String tripId;
    private String pickupLocation;
    private String dropoffLocation;
    private Integer seatNumber;
}
