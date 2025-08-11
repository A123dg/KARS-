package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name="surcharge")
public class Surcharge {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="surcharge_id", length = 36)
    private String surchargeId;

    @ManyToOne
    @JoinColumn(name="invoice_id")
    private Invoice invoice;
    @Column(columnDefinition = "TEXT",name="description",nullable = false)
    private String description;

    @Column(name="amount",nullable = false)
    private BigDecimal amount;


}
