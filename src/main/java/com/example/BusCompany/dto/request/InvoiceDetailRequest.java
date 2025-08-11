package com.example.BusCompany.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvoiceDetailRequest {
    private String tripId;
    private BigDecimal quantity;
    private BigDecimal price;
}
