package com.example.BusCompany.service;

import com.example.BusCompany.dto.request.BookingRequest;
import com.example.BusCompany.dto.request.UpdateBookingRequest;
import com.example.BusCompany.dto.response.BookingResponse;
import com.example.BusCompany.entity.Booking;
import com.example.BusCompany.entity.Trip;
import com.example.BusCompany.mapper.BookingMapper;
import com.example.BusCompany.repository.BookingRepository;
import com.example.BusCompany.repository.TripRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookingService {

    private final TripService tripService;
    private final BookingRepository bookingRepository;
    private final TripRepository tripRepository;
    private final BookingMapper bookingMapper;

    public Booking createBooking(BookingRequest request) {
        Trip trip = tripService.getTripById(request.getTripId());

        if (trip.getAvailableSeats() < request.getSeatNumber()) {
            throw new RuntimeException("Not enough available seats.");
        }

        // Giảm số ghế
        trip.setAvailableSeats(trip.getAvailableSeats() - request.getSeatNumber());
        tripRepository.save(trip);

        Booking booking = new Booking();
        booking.setTrip(trip);
        booking.setPickupLocation(request.getPickupLocation());
        booking.setDropoffLocation(request.getDropoffLocation());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setBookingTime(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    public void cancelBooking(String bookingId) {
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Trip trip = booking.getTrip();

        trip.setAvailableSeats(trip.getAvailableSeats() + booking.getSeatNumber());
        tripRepository.save(trip);

        bookingRepository.delete(booking);
    }

    @Transactional
    public List<Booking> getAllBookings() {
        log.info("Getting all bookings");
        return bookingRepository.findAll();
    }

    @Transactional
    public Booking getBookingById(String bookingId) {
        log.info("Getting booking by id: {}", bookingId);
        return bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID " + bookingId));
    }

    @Transactional
    public Booking updateBooking(String bookingId, UpdateBookingRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        Trip trip = booking.getTrip();
        if(request.getSeatNumber() != null && !request.getSeatNumber().equals(booking.getSeatNumber())) {
            Integer oldSeat = booking.getSeatNumber();
            Integer newSeat = request.getSeatNumber();

            Integer diff= newSeat - oldSeat;
            if(trip.getAvailableSeats() < diff) {
                throw new RuntimeException("Not enough available seats.");
            }
            trip.setAvailableSeats(trip.getAvailableSeats() - diff);
            tripRepository.save(trip);
            booking.setSeatNumber(newSeat);
        }
        bookingMapper.updateBookingFromDto(request, booking);

        return bookingRepository.save(booking);
    }
    @Transactional
    public List<Booking> getBookingByTripId(String tripId) {
        log.info("Getting booking by trip id: {}", tripId);
        return bookingRepository.findByTripTripId(tripId);
    }
    @Transactional
    public BigDecimal getTripPiceByTripId(String tripId) {
        List<Booking> bookings = getBookingByTripId(tripId);
        if(!bookings.isEmpty()) {
            Trip trip = bookings.get(0).getTrip();
            return trip != null ? trip.getPrice() : null;
        }
        return null;
    }
    @Transactional
    public List<BookingResponse> getBookingByUser(String phone)
    {
        List<Booking> bookings=bookingRepository.findByPassenger_Phone(phone);
        return bookings.stream()
                .map(b -> new BookingResponse(
                        b.getBookingId(),
                        b.getTrip().getTripId(),
                        b.getPickupLocation(),
                        b.getDropoffLocation(),
                        b.getSeatNumber(),
                        b.getBookingTime(),
                        b.getTrip().getPrice().multiply(BigDecimal.valueOf(b.getSeatNumber())),
                        b.getPassengerStatus().name()
                ))
                .toList();
    }
}

