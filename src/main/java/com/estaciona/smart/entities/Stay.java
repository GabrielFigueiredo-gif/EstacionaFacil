package com.estaciona.smart.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "stay")
@Entity(name = "Stay")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "ticket")
public class Stay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long ticket; // Identificador / ticket da permanência

    private String observation; // Ex.: batida, acidente, etc.
    @Enumerated(EnumType.STRING)
    private StatusStay status;

    private LocalDateTime dateStart; // Data e horário de entrada.
    private LocalDateTime dateEnd; // Data e horário de saída.

    private BigDecimal kwhConsumed; // Energia consumida (kWh) na vaga com carregador
    private BigDecimal costParking; // Valor total do estacionamento
    private BigDecimal costCharging; // Valor total da recarga elétrica
    private BigDecimal amountPaid; // Valor total pago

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
