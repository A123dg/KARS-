package com.example.BusCompany.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private String bookingId;
    private String tripId;
    private String pickupLocation;
    private String dropOffLocation;
    private Integer seatNumber;
    private LocalDateTime bookingTime;
    private BigDecimal totalPrice;
    private String status;

}
