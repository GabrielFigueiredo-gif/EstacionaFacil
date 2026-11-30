package com.estaciona.smart.dto;

import com.estaciona.smart.entities.StatusStay;
import com.estaciona.smart.entities.Stay;
import java.time.LocalDateTime;

public record StayResponse(
        Long ticket,
        String licensePlate,
        String vacancyName,
        StatusStay status,
        LocalDateTime dateStart,
        LocalDateTime dateEnd,
        String observation
) {
    public StayResponse(Stay stay) {
        this(stay.getTicket(), stay.getVehicle().getLicensePlate(), stay.getVacancy().getName(),
                stay.getStatus(), stay.getDateStart(), stay.getDateEnd(), stay.getObservation());
    }
}