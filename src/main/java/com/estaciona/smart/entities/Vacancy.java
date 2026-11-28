package com.estaciona.smart.entities;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "vacancy")
@Entity(name = "Vacancy")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Vacancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name; // Identificação da vaga, ex.: "A-01"
    private boolean active;

    @Enumerated(EnumType.STRING)
    private Type type; // MOTO, CONVENCIONAL ou ELETRICO (com carregador)
    @Enumerated(EnumType.STRING)
    private StatusVacancy status; // LIVRE, OCUPADO ou OBSTRUIDO

    public Vacancy(String name, Type type, StatusVacancy status) {
        this.name = name;
        this.active = true;
        this.type = type;
        this.status = status;
    }
}
