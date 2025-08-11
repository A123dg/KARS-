package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data

@NoArgsConstructor
@AllArgsConstructor
@Table(name="vehicle")
public class Vehicle {
@Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="vehicle_id", length = 36)
    private String vehicleId;

@Column(name="license_plate",unique = true,nullable = false)
    private String licensePlate;

@Column(name="vehicle_type", nullable = false)
    private String vehicleType;
@Column(name="seat", nullable = false)
private Integer seat;

@Column(name="state",nullable = false)
    @Enumerated(EnumType.STRING)
    private State state;

public enum State{
    AVAILABLE,IN_USE, MAINTENANCE
}
}
