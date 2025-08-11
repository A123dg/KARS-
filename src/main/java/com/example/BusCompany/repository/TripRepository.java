package com.example.BusCompany.repository;

import com.example.BusCompany.entity.Trip;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository

public interface TripRepository extends JpaRepository<Trip, String> {

    boolean existsByDriverUserUserIdAndDepartureTime(String driverId, LocalDate date);

    Optional<Trip> findByTripId(String tripId);

    List<Trip> findByTripStatus(String tripStatus);

   List<Trip> findByAvailableSeatsGreaterThanAndDepartureTime(Integer seats, LocalDate departureTime);

    boolean existsByDate(LocalDate date);

    List<Trip> findByDate(LocalDate date);

    boolean existsByDateAndDepartureLocationAndArrivalLocation(LocalDate date, String departure, String arrival);

    long countByTripStatus(Trip.TripStatus active);

    List<Trip> findByDepartureTimeBetween(Timestamp timestamp, Timestamp timestamp1);

    List<Trip> findByDriverDriverId(String driverId);

    List<Trip> findByVehicleVehicleId(String vehicleId);

    @Query("SELECT t FROM Trip t LEFT JOIN Booking b ON b.trip = t " +
            "GROUP BY t " +
            "ORDER BY COUNT(b.bookingId) DESC")
    List<Trip> findTopTripsByBookingCount(Pageable pageable);

    @Query(value = """
    SELECT DISTINCT t1.* FROM Trip t1
    JOIN Trip t2 ON t1.trip_id <> t2.trip_id
    WHERE 
        LOWER(t1.depature_location) LIKE LOWER(CONCAT('%', :pickup, '%')) AND
        LOWER(t1.arrival_location) LIKE LOWER(CONCAT('%', :arrival, '%')) AND
        t1.vehicle_id IN (
            SELECT v.vehicle_id FROM Vehicle v WHERE v.seat = :seat
        ) AND
        t1.departure_time BETWEEN DATEADD(HOUR, -1, :departureDateTime)\s
                                                                              AND DATEADD(HOUR, 1, :departureDateTime)
""", nativeQuery = true)
    List<Trip> findBySearchConditions(
            @Param("pickup") String pickup,
            @Param("arrival") String arrival,
            @Param("seat") Integer seat,
            @Param("departureDateTime") LocalDateTime departureDateTime
    );


}

