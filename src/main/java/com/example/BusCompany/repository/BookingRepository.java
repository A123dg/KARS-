package com.example.BusCompany.repository;

import com.example.BusCompany.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    boolean existsByPassengerUserIdAndTripTripId(String passengerId, String tripId);

    boolean existsByTripTripIdAndSeatNumber(String tripId, int seatNumber);

    Optional<Booking> findByBookingId(String bookingId);



    List<Booking> findByBookingTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<Booking> findByTripTripId(String tripId);

    List<Booking> findByPassenger_Phone(String phone);
}
