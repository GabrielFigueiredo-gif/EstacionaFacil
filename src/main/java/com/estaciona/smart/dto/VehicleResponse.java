package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vehicle;

public record VehicleResponse(
        Long id,
        String licensePlate,
        String make,
        String model,
        Type type
) {

    public VehicleResponse(Vehicle vehicle) {

        this(
                vehicle.getId(),
                vehicle.getLicensePlate(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getType()
        );
    }
}
