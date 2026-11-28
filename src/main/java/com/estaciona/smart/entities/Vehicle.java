package com.estaciona.smart.entities;

import jakarta.persistence.*;
import lombok.*;


@Table(name = "vehicle")
@Entity(name = "Vehicle")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    private Type type;

    private String make;
    private String model;

    public Vehicle(String licensePlate, Type type, String make, String model) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.make = make;
        this.model = model;
    }
}
