package com.example.BusCompany.controller;

import com.example.BusCompany.dto.request.BookingRequest;
import com.example.BusCompany.dto.request.UpdateBookingRequest;
import com.example.BusCompany.dto.response.BookingResponse;
import com.example.BusCompany.dto.response.TripResponse;
import com.example.BusCompany.entity.Booking;
import com.example.BusCompany.entity.User;
import com.example.BusCompany.service.BookingService;
import com.example.BusCompany.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@ResponseBody
@RequestMapping("/api/booking")
public class BookingController {
    private final BookingService bookingService;
    private final TripService tripService;
    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable String tripId) {
        TripResponse trip = tripService.getTripResponseById(tripId);
        return ResponseEntity.ok(trip);
    }

    @PostMapping("/{tripId}")
    public ResponseEntity<?> createBooking(
            @PathVariable String tripId,
            @RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(request);
        return ResponseEntity.ok(booking);
    }

    @PutMapping("/update/{bookingId}")
    public ResponseEntity<?> updateBooking(
            @PathVariable String bookingId,
            @RequestBody UpdateBookingRequest request) {
        Booking booking = bookingService.updateBooking(bookingId, request);
        return ResponseEntity.ok(booking);
    }
    @GetMapping("/history")
    public ResponseEntity<List<BookingResponse>> getMyBookings(@AuthenticationPrincipal User user) {
        List<BookingResponse> bookings=bookingService.getBookingByUser(user.getPhone());
        return ResponseEntity.ok(bookings);
    }
}
