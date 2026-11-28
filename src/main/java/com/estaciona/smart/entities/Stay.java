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
    private BigDecimal costCharging; // Valor total da recarga elétrica (kwhConsumed x preço energia (kWh) )
    private BigDecimal amountPaid; // Valor total pago (costParking + costCharging)

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_vehicle")
    private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_vacancy")
    private Vacancy vacancy;

    public Stay(nome_DTO_de_cadastro datas) {
        this.observation = datas.observation();
        this.status = StatusStay.ATIVA;
        this.dateStart = datas.dateStart();
        this.dateEnd = datas.dateEnd();
        this.kwhConsumed = datas.kwhConsumed();
        this.costParking = datas.costParking();
        this.costCharging = datas.costCharging();
        this.amountPaid = datas.amountPaid();
        this.vehicle = datas.vehicle();
        this.vacancy = datas.vacancy();
    }
    public void updateInfos(nome_DTO_atualizar datas){
        if (this.status != StatusStay.ATIVA) throw new IllegalArgumentException("Permanencia deve está ativa");
        if (datas.observation() != null) this.observation = datas.observation();
        if (datas.dateStart() != null) this.dateStart = datas.dateStart();

    }
    public void finish(nome_DTO_saida_do_veiculo datas) {
        if (this.status != StatusStay.ATIVA) throw new IllegalArgumentException("Permanencia deve está ativa");
        if (datas.kwhConsumed() != null) this.kwhConsumed = datas.kwhConsumed();
        if (datas.costCharging() != null) this.costCharging = datas.costCharging();

        this.dateEnd = datas.dateEnd();
        this.status = StatusStay.FINALIZADA;
        this.costParking = datas.costParking();
        this.amountPaid = datas.amountPaid();

    }
    public void cancel(){
        if (this.status == StatusStay.CANCELADA) {
            throw new IllegalArgumentException("Ticket já está cancelado");
        }
        if (this.status == StatusStay.FINALIZADA) {
            throw new IllegalArgumentException("Ticket já está Finalizado e não pode ser alterado");
        }
        this.status = StatusStay.CANCELADA;
    }
    public boolean isCancelled(){
        return this.status == StatusStay.CANCELADA;
    }

}
