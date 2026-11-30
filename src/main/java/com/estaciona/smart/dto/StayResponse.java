package com.estaciona.smart.dto;

import com.estaciona.smart.entities.StatusStay;
import com.estaciona.smart.entities.Stay;
import com.estaciona.smart.entities.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StayResponse(
        Long ticket,
        String licensePlate,
        String model,
        String vacancyName,
        Type vacancyType,
        StatusStay status,
        LocalDateTime dateStart,
        LocalDateTime dateEnd,
        BigDecimal kwhConsumed,
        BigDecimal costParking,
        BigDecimal costCharging,
        BigDecimal amountPaid,
        String observation
) {
    public StayResponse(Stay stay) {
        this(stay.getTicket(),
                stay.getVehicle().getLicensePlate(),
                stay.getVehicle().getModel(),
                stay.getVacancy().getName(),
                stay.getVacancy().getType(),
                stay.getStatus(),
                stay.getDateStart(),
                stay.getDateEnd(),
                stay.getKwhConsumed(),
                stay.getCostParking(),
                stay.getCostCharging(),
                stay.getAmountPaid(),
                stay.getObservation());
    }
}