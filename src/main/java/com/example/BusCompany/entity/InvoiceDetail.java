package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data

@AllArgsConstructor
@NoArgsConstructor
@Table(name="invoice_detail")
public class InvoiceDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="invoice_detail_id", length = 36)
    private String invoiceDetailId;

    @ManyToOne
    @JoinColumn(name="invoice_id",nullable = false)
    private Invoice invoice;

    @Column(name="item_description",nullable = false)
    private String itemDescription;

    @Column(name="unit_price",nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_price",nullable = false)
    private BigDecimal totalPrice;
}
