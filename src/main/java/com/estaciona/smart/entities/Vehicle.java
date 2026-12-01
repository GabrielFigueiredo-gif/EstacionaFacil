package com.estaciona.smart.entities;

import com.estaciona.smart.dto.VehicleUpdateRequest;
import com.estaciona.smart.dto.VehicleCreateRequest;
import jakarta.persistence.*;
import lombok.*;


@Table(name = "vehicle")
@Entity(name = "Vehicle")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    private Type type;

    private String make; // marca
    private String model; // modelo

    public static String normalizePlate(String plate) {
        return plate == null ? null : plate.strip().toUpperCase();
    }
    public Vehicle(VehicleCreateRequest datas) {
        this.licensePlate = normalizePlate(datas.licensePlate());
        this.type = datas.type();
        this.make = datas.make();
        this.model = datas.model();
    }
    public void updateInfos(VehicleUpdateRequest datas){
        if (datas.make() == null && datas.model() == null && datas.type() == null) {
            throw new IllegalArgumentException("Informe ao menos um campo para atualizar");
        }
        if (datas.type() != null) this.type = datas.type();
        if (datas.make() != null) this.make = datas.make().strip();
        if (datas.model() != null) this.model = datas.model().strip();
    }
}
