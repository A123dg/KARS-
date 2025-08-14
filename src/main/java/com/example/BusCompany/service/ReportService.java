package com.example.BusCompany.service;

import com.example.BusCompany.dto.*;
import com.example.BusCompany.entity.Booking;
import com.example.BusCompany.entity.Invoice;
import com.example.BusCompany.entity.Trip;
import com.example.BusCompany.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportService {

    private final BookingRepository bookingRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    @Transactional(readOnly = true)
    public DashboardStatistics getDashboardStatistics() {
        log.info("Lấy thống kê tổng quan");

        long totalUsers = userRepository.count();
        long totalDrivers = driverRepository.count();
        long totalVehicles = vehicleRepository.count();
        long totalTrips = tripRepository.count();
        long totalBookings = bookingRepository.count();

        long activeTrips = tripRepository.countByTripStatus(Trip.TripStatus.ONBOARD);
        long completedTrips = tripRepository.countByTripStatus(Trip.TripStatus.COMPLETED);
        long cancelledTrips = tripRepository.countByTripStatus(Trip.TripStatus.CANCELLED);

        BigDecimal  totalRevenue= invoiceRepository.findAll().stream()
                .filter(invoice -> invoice.getPaymentStatus() == Invoice.PaymentStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardStatistics(
                totalUsers,
         totalTrips,
        totalBookings,
        totalRevenue
        );
    }

    @Transactional(readOnly = true)
    public TimeBasedStatistics getTimeBasedStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Lấy thống kê theo thời gian");
        List<Invoice> invoicesInRange = invoiceRepository.findByCreateAtBetween(startDate,endDate);
        List<Booking> bookingsInRange = bookingRepository.findByBookingTimeBetween(startDate, endDate);
        List<Trip> tripsInRange = tripRepository.findByDepartureTimeBetween(Timestamp.valueOf(startDate), Timestamp.valueOf(endDate));

        long totalBookings = bookingsInRange.size();
        long totalTrips = tripsInRange.size();
        long completedTrips = tripsInRange.stream().filter(trip -> trip.getTripStatus() == Trip.TripStatus.COMPLETED).count();
        long cancelledTrips = tripsInRange.stream().filter(trip -> trip.getTripStatus() == Trip.TripStatus.CANCELLED).count();

        BigDecimal totalRevenue = invoicesInRange.stream()
                .filter(invoice -> invoice.getPaymentStatus() == Invoice.PaymentStatus.PAID)
                .map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add) ;// hoặc getAmount, tùy field bạn đặt




        return new TimeBasedStatistics(totalBookings, totalTrips, completedTrips, cancelledTrips, totalRevenue);
    }

    @Transactional(readOnly = true)
    public List<DriverStatistics> getDriverStatistics() {
        log.info("Lấy thống kê tài xế");

        return driverRepository.findAll().stream().map(driver -> {
            List<Trip> driverTrips = tripRepository.findByDriverDriverId(driver.getDriverId());
            long totalTrips = driverTrips.size();
            long completedTrips = driverTrips.stream().filter(trip -> trip.getTripStatus() == Trip.TripStatus.COMPLETED).count();
            long cancelledTrips = driverTrips.stream().filter(trip -> trip.getTripStatus() == Trip.TripStatus.CANCELLED).count();
            double completionRate = totalTrips > 0 ? (double) completedTrips / totalTrips * 100 : 0;

            return new DriverStatistics(driver.getDriverId(), driver.getUser().getName(), totalTrips, completedTrips, cancelledTrips, completionRate);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VehicleStatistics> getVehicleStatistics() {
        log.info("Lấy thống kê xe");

        return vehicleRepository.findAll().stream().map(vehicle -> {
            List<Trip> vehicleTrips = tripRepository.findByVehicleVehicleId(vehicle.getVehicleId());
            long totalTrips = vehicleTrips.size();
            long completedTrips = vehicleTrips.stream().filter(trip -> trip.getTripStatus() == Trip.TripStatus.COMPLETED).count();
            long cancelledTrips = vehicleTrips.stream().filter(trip -> trip.getTripStatus() == Trip.TripStatus.CANCELLED).count();
            double utilizationRate = totalTrips > 0 ? (double) completedTrips / totalTrips * 100 : 0;

            return new VehicleStatistics(vehicle.getVehicleId(), vehicle.getLicensePlate(), vehicle.getVehicleType(), totalTrips, completedTrips, cancelledTrips, utilizationRate);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RevenueReport getRevenueReport(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Lấy báo cáo doanh thu");

        List<Invoice> paidInvoices = invoiceRepository.findByPaymentStatusAndCreateAtBetween(Invoice.PaymentStatus.PAID, startDate, endDate);

        BigDecimal totalRevenue = paidInvoices.stream()
                .filter(invoice -> invoice.getPaymentStatus() == Invoice.PaymentStatus.PAID)
                .map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add) ;
        BigDecimal averageRevenuePerBooking = paidInvoices.isEmpty()
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(paidInvoices.size()), 2, RoundingMode.HALF_UP);
        Map<String, BigDecimal> dailyRevenue = new HashMap<>();
        paidInvoices.forEach(invoice -> {
            String dateKey = invoice.getCreateAt().toLocalDate().toString();
            dailyRevenue.merge(dateKey, invoice.getTotalAmount(), BigDecimal::add);
        });

        return new RevenueReport(totalRevenue, averageRevenuePerBooking, dailyRevenue, paidInvoices.size());
    }

    // Các lớp DTO giống như code bạn gửi, không cần đổi
}
