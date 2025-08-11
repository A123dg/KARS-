package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity

@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="booking_id", length = 36)
    private String bookingId;

    @ManyToOne
    @JoinColumn(name="passenger_id")
    private User passenger;

    @ManyToOne
    @JoinColumn(name="trip_id")
    private Trip trip;

    @Column(name="pickup_location",nullable = false)
    private String pickupLocation;

    @Column(name="dropoff_location",nullable = false)
    private String dropoffLocation;

    @Column(name="seat_number", nullable = false)
    private Integer seatNumber;
    @Column(name="booking_time",nullable = false)
    private LocalDateTime bookingTime;



    @Column(name="passenger_status")
    @Enumerated(EnumType.STRING)
    private PassengerStatus passengerStatus;

    public enum PassengerStatus{
        PENDING, ONBOARD, COMPLETED, CANCEL
    }
}
