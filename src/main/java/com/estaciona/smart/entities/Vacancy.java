package com.estaciona.smart.entities;

import com.estaciona.smart.dto.VacancyCreateRequest;
import com.estaciona.smart.dto.VacancyUpdateRequest;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "vacancy")
@Entity(name = "Vacancy")
@Getter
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

    public Vacancy(VacancyCreateRequest datas) {
        this.name = normalizeName(datas.name());
        this.active = true;
        this.type = datas.type();
        this.status = StatusVacancy.LIVRE;
    }
    public void updateInfos(VacancyUpdateRequest datas){
        if (!this.getActive()) throw new IllegalArgumentException("Vaga desativada não pode ser alterada");
        if (this.status == StatusVacancy.OCUPADO) throw new IllegalArgumentException("Vaga ocupada não pode ser alterada");
        if (datas.name() != null) this.name = normalizeName(datas.name());
        if (datas.type() != null) this.type = datas.type();

    }
    public void deactivate(){
        if (this.status == StatusVacancy.OCUPADO){
            throw new IllegalArgumentException("Vaga ocupada não pode ser desativada");
        }
        if (!this.getActive()){
            throw new IllegalArgumentException("Vaga já está desativada");
        }
        this.active = false;
    }

    public void reactivate(){
        if (this.getActive()){
            throw new IllegalArgumentException("Vaga já está ativa");
        }
        this.active = true;
    }
    public void obstruct() {
        if (!this.active)
            throw new IllegalArgumentException("Vaga desativada não pode ser obstruída");
        if (this.status == StatusVacancy.OCUPADO)
            throw new IllegalArgumentException("Vaga ocupada não pode ser obstruída");
        if (this.status == StatusVacancy.OBSTRUIDO)
            throw new IllegalArgumentException("Vaga já está obstruída");
        this.status = StatusVacancy.OBSTRUIDO;
    }

    public void unobstruct() {
        if (!this.active)
            throw new IllegalArgumentException("Vaga desativada não pode ser alterada");
        if (this.status != StatusVacancy.OBSTRUIDO)
            throw new IllegalArgumentException("Vaga não está obstruída");
        this.status = StatusVacancy.LIVRE;
    }
    public void occupy() {
        if (!this.active) throw new IllegalArgumentException("Vaga desativada não pode ser ocupada");
        if (this.status != StatusVacancy.LIVRE) throw new IllegalArgumentException("Vaga não está livre");
        this.status = StatusVacancy.OCUPADO;
    }

    public void release() {
        if (this.status != StatusVacancy.OCUPADO) throw new IllegalArgumentException("Vaga não está ocupada");
        this.status = StatusVacancy.LIVRE;
    }
    public static String normalizeName(String name){
        return name == null ? null : name.trim().toUpperCase();
    }
}