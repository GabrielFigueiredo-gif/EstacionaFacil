package com.estaciona.smart.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "stay")
@Entity(name = "Stay")
@Getter
@NoArgsConstructor
@EqualsAndHashCode(of = "ticket")
public class Stay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticket;

    private String observation;

    @Enumerated(EnumType.STRING)
    private StatusStay status;

    private LocalDateTime dateStart;
    private LocalDateTime dateEnd;

    private BigDecimal kwhConsumed;
    private BigDecimal costParking;
    private BigDecimal costCharging;
    private BigDecimal amountPaid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_vehicle")
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_vacancy")
    private Vacancy vacancy;

    public Stay(Vehicle vehicle, Vacancy vacancy, String observation) {
        vacancy.occupy();
        this.vehicle = vehicle;
        this.vacancy = vacancy;
        this.observation = blankToNull(observation);
        this.status = StatusStay.ATIVA;
        this.dateStart = LocalDateTime.now();
    }

    public void updateObservation(String observation) {
        if (isCancelled()) throw new IllegalArgumentException("Permanência cancelada não pode ser alterada");
        this.observation = blankToNull(observation);
    }

    public void finish(LocalDateTime dateEnd, BigDecimal kwhConsumed, BigDecimal costParking,
                       BigDecimal costCharging, BigDecimal amountPaid, String observation) {
        if (this.status != StatusStay.ATIVA) throw new IllegalArgumentException("Permanência deve estar ativa");
        if (dateEnd.isBefore(this.dateStart)) throw new IllegalArgumentException("A saída não pode ser antes da entrada");
        this.dateEnd = dateEnd;
        this.kwhConsumed = kwhConsumed;
        this.costParking = costParking;
        this.costCharging = costCharging;
        this.amountPaid = amountPaid;
        if (observation != null) this.observation = blankToNull(observation);
        this.status = StatusStay.FINALIZADA;
        this.vacancy.release();
    }

    public void cancel() {
        if (this.status == StatusStay.CANCELADA) throw new IllegalArgumentException("Permanência já está cancelada");
        if (this.status == StatusStay.FINALIZADA) throw new IllegalArgumentException("Permanência já está finalizada e não pode ser alterada");
        this.status = StatusStay.CANCELADA;
        this.vacancy.release();
    }

    public boolean isCancelled() {
        return this.status == StatusStay.CANCELADA;
    }

    private static String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.strip();
    }
}