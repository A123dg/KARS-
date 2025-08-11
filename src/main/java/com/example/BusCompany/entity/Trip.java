package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "trip")
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "trip_id", length = 36)
    private String tripId;

    @ManyToOne
    @JoinColumn(name = "driver_id", referencedColumnName = "user_id")
    private Driver driver;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "depature_location", nullable = false,columnDefinition = "NVARCHAR(255)")
    private String departureLocation;

    @Column(name = "arrival_location", nullable = false,columnDefinition = "NVARCHAR(255)")
    private String arrivalLocation;

    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "available_seat", nullable = false)
    private Integer availableSeats;

    @Column(name = "driver_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DriverStatus driverStatus;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "trip_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TripStatus tripStatus;

    public enum DriverStatus {
        READY, DRIVING, DONE
    }

    public enum TripStatus {
        SCHEDULED, ONBOARD, COMPLETED, CANCELLED
    }
}
