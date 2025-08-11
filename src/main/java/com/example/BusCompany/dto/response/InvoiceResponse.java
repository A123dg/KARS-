package com.example.BusCompany.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class InvoiceResponse {
    private String invoiceId;
    private String departureLocation;
    private String arrivalLocation;
    private LocalDateTime departureTime;
    private BigDecimal totalAmount;
}
