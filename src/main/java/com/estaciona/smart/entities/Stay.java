package com.estaciona.smart.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "stay")
@Entity(name = "Stay")
@Getter
@Setter
@AllArgsConstructor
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

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_vehicle")
    private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_vacancy")
    private Vacancy vacancy;

    public Stay(Long ticket, String observation, StatusStay status, LocalDateTime dateStart, LocalDateTime dateEnd, BigDecimal kwhConsumed, BigDecimal costParking, BigDecimal costCharging, BigDecimal amountPaid, Vehicle vehicle, Vacancy vacancy) {
        this.ticket = ticket;
        this.observation = observation;
        this.status = status;
        this.dateStart = dateStart;
        this.dateEnd = dateEnd;
        this.kwhConsumed = kwhConsumed;
        this.costParking = costParking;
        this.costCharging = costCharging;
        this.amountPaid = amountPaid;
        this.vehicle = vehicle;
        this.vacancy = vacancy;
    }
}
