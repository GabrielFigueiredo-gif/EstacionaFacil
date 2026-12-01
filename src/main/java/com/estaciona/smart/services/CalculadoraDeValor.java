package com.estaciona.smart.services;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.infra.ParkingProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Component
public class CalculadoraDeValor {
    private final Long toleranceMinutes;
    private final Map<Type, BigDecimal> pricePerHour;
    private final long freeHoursElectric;
    private final BigDecimal pricePerKwh;

    public CalculadoraDeValor(ParkingProperties properties) {
        Objects.requireNonNull(properties, "ParkingProperties não pode ser nulo");
        Duration tolerance = Objects.requireNonNull(properties.tolerance(), "tolerance não pode ser nula");
        this.toleranceMinutes = tolerance.toMinutes();
        this.pricePerHour = Objects.requireNonNull(properties.hourlyRate(), "hourlyRate não pode ser nulo");
        this.freeHoursElectric = properties.freeHours();
        this.pricePerKwh = Objects.requireNonNull(properties.pricePerKwh(), "priceperKwh não pode ser nulo");
        for (Type t : Type.values()) {
            Objects.requireNonNull(properties.hourlyRate().get(t), "Tarifa não configurada para o tipo: " + t);
        }

    }

    public record Result(
            long minutes,
            long chargedHours,
            BigDecimal costParking,
            BigDecimal costCharging,
            BigDecimal total
    ) {}

    public Result calcular(
            LocalDateTime start,
            LocalDateTime end,
            Type vehicleType,
            Type vacancyType,
            BigDecimal kwhConsumed
    ) {
        if (start == null || end == null || end.isBefore(start)) {
            throw  new IllegalArgumentException("Período de permanência inválido.");
        }
        boolean electricVacancy = vacancyType == Type.ELETRICO;
        long minutes = Duration.between(start, end).toMinutes();

        long hours = 0;
        if (minutes > toleranceMinutes) {
            hours = (minutes + 59) / 60;                       // horas iniciadas (arredonda pra cima)
            if (electricVacancy) hours = Math.max(0, hours - freeHoursElectric);
        }

        BigDecimal rate = Objects.requireNonNull(pricePerHour.get(vehicleType), "Tarifa não configurada para o tipo: " + vehicleType);

        BigDecimal costParking = rate
                .multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal costCharging = (electricVacancy && kwhConsumed != null)
                ? kwhConsumed.multiply(pricePerKwh).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = costParking.add(costCharging).setScale(2, RoundingMode.HALF_UP);
        return new Result(minutes, hours, costParking, costCharging, total);
    }
}