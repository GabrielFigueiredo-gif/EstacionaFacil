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
    private Boolean active;

    @Enumerated(EnumType.STRING)
    private Type type; // MOTO, CONVENCIONAL ou ELETRICO (com carregador)
    @Enumerated(EnumType.STRING)
    private StatusVacancy status; // LIVRE, OCUPADO ou OBSTRUIDO

    public Vacancy(nome_DTO_cadastrar_vaga datas) {
        this.name = datas.name();
        this.active = datas.true();
        this.type = datas.type();
        this.status = datas.status();
    }
    public updateInfos(nome_DTO_atualiza_vaga datas){
        if (datas.name() != null) this.name = datas.name();
        if (datas.type() != null) this.type = datas.type();

    }
    public void deactivate(){
        if (!this.getActive()){
            throw  new IllegalArgumentException("Vacancy deativado");
        }
        this.active = false;
    };

    public void reactivate(){
        if (this.getActive()){
            throw  new IllegalArgumentException("Vacancy ativado");
        }
        this.active = true;
    };
}
