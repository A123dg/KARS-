package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data

@AllArgsConstructor
@NoArgsConstructor
@Table(name="invoice")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="invoice_id", length = 36)
    private String invoiceId;

    @OneToOne
    @JoinColumn(name="booking_id")
    private Booking booking;

    @Column(name="total_amount",nullable=false)
    private BigDecimal totalAmount;

    @Column(name="create_at",nullable = false)
    private LocalDateTime createAt;

    @Column(name="payment_status")
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
    public enum PaymentStatus{
        PENDING, PAID, CANCEL,UNPAID
    }
}
