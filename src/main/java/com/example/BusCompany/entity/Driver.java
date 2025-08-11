package com.example.BusCompany.entity;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name ="driver" )
public class Driver {
    @Id
    @Column(name = "user_id", length = 36) // Đảm bảo độ dài khớp với UUID
    private String driverId;

    @OneToOne
    @MapsId
    @JoinColumn(name= "user_id", referencedColumnName = "user_id")
    private User user;

    @Column(name="license_number", nullable = false)
    private String licenseNumber;

    @Column(name="experience_years")
    private Integer experienceYears;

    @Column(name="driver_status")
    @Enumerated(EnumType.STRING)
    private DriverStatus driverStatus;

    public enum DriverStatus{
        READY, DRIVING, DONE
    }
}
