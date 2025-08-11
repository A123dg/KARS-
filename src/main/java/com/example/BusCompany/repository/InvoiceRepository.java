package com.example.BusCompany.repository;

import com.example.BusCompany.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {
    Invoice findByInvoiceId(String invoiceId);

    long countByPaymentStatus(Invoice.PaymentStatus paymentStatus);

    List<Invoice> findByCreateAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<Invoice> findByPaymentStatusAndCreateAtBetween(Invoice.PaymentStatus paymentStatus, LocalDateTime startDate, LocalDateTime endDate);

    Invoice findByBookingBookingId(String bookingId);

    void deleteByInvoiceId(String invoiceId);
}
