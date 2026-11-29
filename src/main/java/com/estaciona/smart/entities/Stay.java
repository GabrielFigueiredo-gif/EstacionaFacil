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
    private Long ticket; // Identificador / ticket da permanência

    private String observation; // Ex.: batida, acidente, etc.
    @Enumerated(EnumType.STRING)
    private StatusStay status;

    private LocalDateTime dateStart; // Data e horário de entrada.
    private LocalDateTime dateEnd; // Data e horário de saída.

    private BigDecimal kwhConsumed; // Energia consumida (kWh) na vaga com carregador
    private BigDecimal costParking; // Valor total do estacionamento
    private BigDecimal costCharging; // Valor total da recarga elétrica (kwhConsumed x preço energia (kWh) )
    private BigDecimal amountPaid; // Valor total pago (costParking + costCharging)

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_vehicle")
    private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_vacancy")
    private Vacancy vacancy;

    public Stay(nome_DTO_de_cadastro datas, Vacancy vacancy, Vehicle vehicle) {
        this.observation = datas.observation();
        this.status = StatusStay.ATIVA;
        this.dateStart = LocalDateTime.now();
        this.vehicle = vehicle;
        this.vacancy = vacancy;
    }
    public void updateInfos(nome_DTO_atualizar datas){
        if (this.status != StatusStay.ATIVA) throw new IllegalArgumentException("Permanencia deve está ativa");
        if (datas.observation() != null) this.observation = datas.observation();

    }
    public void finish(LocalDateTime dateEnd, BigDecimal kwhConsumed, BigDecimal costParking, BigDecimal costCharging, BigDecimal amountPaid, String observation) {
        if (this.status != StatusStay.ATIVA) throw new IllegalArgumentException("Permanência deve estar ativa");
        this.dateEnd = dateEnd;
        this.kwhConsumed = kwhConsumed;
        this.costParking = costParking;
        this.costCharging = costCharging;
        this.amountPaid = amountPaid;
        if (observation != null) this.observation = blankToNull(observation);
        this.status = StatusStay.FINALIZADA;
        this.vacancy.release();
    }
    public void cancel(){
        if (this.status == StatusStay.CANCELADA) {
            throw new IllegalArgumentException("Ticket já está cancelado");
        }
        if (this.status == StatusStay.FINALIZADA) {
            throw new IllegalArgumentException("Ticket já está Finalizado e não pode ser alterado");
        }
        this.status = StatusStay.CANCELADA;
//        this.vehicle.realease();
    }
    public boolean isCancelled(){
        return this.status == StatusStay.CANCELADA;
    }
//    private static String blankToNull(String text) {
//        return (text == null || text.isBlank()) ? null : text.strip();
//    }
}
