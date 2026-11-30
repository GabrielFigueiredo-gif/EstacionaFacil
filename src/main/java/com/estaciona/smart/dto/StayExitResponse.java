package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Stay;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public record StayExitResponse(
        Long ticket,
        String licensePlate,
        String vacancyName,
        LocalDateTime dateStart,
        LocalDateTime dateEnd,
        long minutes,
        long chargedHours,
        BigDecimal kwhConsumed,
        BigDecimal costParking,
        BigDecimal costCharging,
        BigDecimal amountPaid,
        String observation
) {
    public StayExitResponse(Stay stay, long chargedHours) {
        this(stay.getTicket(),
                stay.getVehicle().getLicensePlate(),
                stay.getVacancy().getName(),
                stay.getDateStart(),
                stay.getDateEnd(),
                Duration.between(stay.getDateStart(), stay.getDateEnd()).toMinutes(),
                chargedHours,
                stay.getKwhConsumed(),
                stay.getCostParking(),
                stay.getCostCharging(),
                stay.getAmountPaid(),
                stay.getObservation());
    }
}