package com.estaciona.smart.entities;

import com.estaciona.smart.dto.nome_DTO_atualizar_veiculo;
import com.estaciona.smart.dto.nome_DTO_cadastra_veiculo;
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

    private String make; // marca
    private String model; // modelo

    private boolean active = true;

    public Vehicle(nome_DTO_cadastra_veiculo datas) {
        this.licensePlate = datas.licensePlate();
        this.type = datas.type();
        this.make = datas.make();
        this.model = datas.model();
        this.active = true;
    }
    public void updateInfos(nome_DTO_atualizar_veiculo datas){
        if (datas.licensePlate() != null) this.licensePlate = datas.licensePlate();
        if (datas.type() != null) this.type = datas.type();
        if (datas.make() != null) this.make = datas.make();
        if (datas.model() != null) this.model = datas.model();
    }
}
