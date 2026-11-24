package com.estaciona.smart.entities;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "vaga")
@Entity(name = "Vaga")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Vaga {

    @Id
    @GeneratedValue
    private Long id;
    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoVaga tipo;
    private String status;

    public Vaga(String nome, TipoVaga tipo, String status) {
        this.nome = nome;
        this.tipo = tipo;
        this.status = status;
    }
}
