package com.example.BusCompany.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data

@AllArgsConstructor
@NoArgsConstructor
@Table(name ="vehicle_assignment")
public class VehicleAssignment {
    @Id
    @GeneratedValue(strategy =  GenerationType.UUID )
    @Column(name="assignment_id", length = 36)
    private String assignmentId;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name="driver_id", referencedColumnName = "user_id")
    private Driver driver;

    @Column(name="assigned_time")
    private LocalDateTime assignedTime;

    @Column (name="return_time")
    private LocalDateTime returnTime;
}
