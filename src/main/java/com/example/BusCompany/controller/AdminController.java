package com.example.BusCompany.controller;

import com.example.BusCompany.dto.DashboardStatistics;
import com.example.BusCompany.entity.*;
import com.example.BusCompany.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final BookingService bookingService;
    private final VehicleService vehicleService;
    private final TripService tripService;
    private final InvoiceService invoiceService;
    private final ReportService reportService;
    private final DriverService driverService;
@GetMapping("/users")
    public ResponseEntity<List<User>> getUsers()
{
    List<User> users =  userService.getAllUsers();
    return ResponseEntity.ok(users);
}
@GetMapping("/trips")
    public ResponseEntity<List<Trip>> getTrips()
    {
        List<Trip> trips = tripService.getAllTrips();
        return ResponseEntity.ok(trips);
    }
@GetMapping("/invoices")
    public ResponseEntity<List<Invoice>> getInvoice()
{
    List<Invoice> invoices = invoiceService.getAllInvoices();
    return ResponseEntity.ok(invoices);
}

@GetMapping("/dashboard")
    public ResponseEntity<DashboardStatistics> getDashBorad()
{
    DashboardStatistics dashboardStatistics= reportService.getDashboardStatistics();
    return ResponseEntity.ok(dashboardStatistics);
}
@GetMapping("/bookings")
public ResponseEntity<List<Booking>> getBooking()
{
    List<Booking> bookings = bookingService.getAllBookings();
    return ResponseEntity.ok(bookings);
}
@GetMapping("/vehicles")
    public ResponseEntity<List<Vehicle>> getVehicle()
{ List<Vehicle> vehicles = vehicleService.getAllVehicles();
    return ResponseEntity.ok(vehicles);
}
@GetMapping("/drivers")
    public ResponseEntity<List<Driver>> getDriver()
{
    List<Driver> drivers = driverService.getAllDrivers();
    return ResponseEntity.ok(drivers);
}
}