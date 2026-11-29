package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vehicle;

public record DadosDetalhamentoVehicle(
        Long id,
        String placa,
        String marca,
        String modelo,
        Type tipo,
        boolean ativo
) {

    public DadosDetalhamentoVehicle(Vehicle vehicle) {

        this(
                vehicle.getId(),
                vehicle.getLicensePlate(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getType(),
                vehicle.isActive()
        );
    }
}
