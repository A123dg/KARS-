package com.example.BusCompany.service;

import com.example.BusCompany.dto.request.InvoiceRequest;
import com.example.BusCompany.dto.response.InvoiceResponse;
import com.example.BusCompany.entity.Booking;
import com.example.BusCompany.entity.Invoice;
import com.example.BusCompany.entity.InvoiceDetail;
import com.example.BusCompany.repository.BookingRepository;
import com.example.BusCompany.repository.InvoiceDetailRepository;
import com.example.BusCompany.repository.InvoiceRepository;
import com.example.BusCompany.repository.TripRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvoiceService {
    private final BookingService bookingService;
    private final InvoiceRepository invoiceRepository;
    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;

    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request, String phone)
    {
       Booking booking=bookingService.getBookingById(request.getBookingId());
        log.info("Create invoice with Trip ID: {}",bookingRepository.findByBookingId(request.getBookingId()));
        if(!booking.getPassenger().getPhone().equals(phone))
        {
            throw new RuntimeException("Bạn không thể xem hoas đơn này");
        }

        BigDecimal totalPrice= booking.getTrip().getPrice();
        BigDecimal totalAmount = totalPrice.multiply(BigDecimal.valueOf(booking.getSeatNumber()));


        Invoice invoice = new Invoice();
        invoice.setInvoiceId(UUID.randomUUID().toString());
        invoice.setBooking(booking);
        invoice.setTotalAmount(totalAmount);
        invoice.setCreateAt(LocalDateTime.now());

        InvoiceDetail detail= new InvoiceDetail();
        detail.setInvoice(invoice);
        detail.setItemDescription("Thanh tóoán chuyến đi từ" + booking.getPickupLocation()  +"đến" + booking.getDropoffLocation());
        detail.setTotalPrice(totalPrice);
        invoiceDetailRepository.save(detail);
        return new InvoiceResponse(invoice.getInvoiceId(),
                booking.getTrip().getDepartureLocation(),
                booking.getTrip().getArrivalLocation(),
                booking.getTrip().getDepartureTime(),
                totalPrice);
    }
    @Transactional
    public Invoice getInvoiceById(String invoiceId) {
        log.info("Getting invoice by id: {}", invoiceId);
        return invoiceRepository.findByInvoiceId(invoiceId);
    }

    @Transactional
    public List<Invoice> getAllInvoices() {
        log.info("Getting all invoices");
        return invoiceRepository.findAll();
    }
    public InvoiceResponse getInvoiceById(String invoiceId,String phone) {
        Invoice invoice=invoiceRepository.findByInvoiceId(invoiceId);
        if(!invoice.getBooking().getPassenger().getPhone().equals(phone))
        {
            throw new RuntimeException("Bạn không thể xem hóa đơn này");
        }
        return new InvoiceResponse(invoice.getInvoiceId(),
                invoice.getBooking().getTrip().getDepartureLocation(),
                invoice.getBooking().getDropoffLocation(),
                invoice.getBooking().getTrip().getDepartureTime(),
                invoice.getTotalAmount());
    }
    public void deleteInvoice(String invoiceId)
    {
        log.info("Deleting invoice with id: {}", invoiceId);
        invoiceRepository.deleteByInvoiceId(invoiceId);
    }
}
