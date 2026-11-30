package com.estaciona.smart.services;

import com.estaciona.smart.entities.Type;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CalculadoraDeValor {

    private final long toleranceMinutes;
    private final Map<Type, BigDecimal> pricePerHour;
    private final long freeHoursElectric;
    private final BigDecimal pricePerKwh;

    public CalculadoraDeValor(
            @Value("${estacionamento.tolerancia-minutos:15}") long toleranceMinutes,
            @Value("${estacionamento.preco-hora.moto:3.00}") BigDecimal motoPrice,
            @Value("${estacionamento.preco-hora.convencional:5.00}") BigDecimal carPrice,
            @Value("${estacionamento.preco-hora.eletrico:5.00}") BigDecimal evPrice,
            @Value("${estacionamento.horas-gratis-eletrica:1}") long freeHoursElectric,
            @Value("${estacionamento.preco-kwh:2.00}") BigDecimal pricePerKwh) {
        this.toleranceMinutes = toleranceMinutes;
        this.pricePerHour = Map.of(Type.MOTO, motoPrice, Type.CONVENCIONAL, carPrice, Type.ELETRICO, evPrice);
        this.freeHoursElectric = freeHoursElectric;
        this.pricePerKwh = pricePerKwh;
    }

    public record Result(long minutes, long chargedHours, BigDecimal costParking,
                         BigDecimal costCharging, BigDecimal total) {}

    public Result calcular(LocalDateTime start, LocalDateTime end,
                           Type vehicleType, Type vacancyType, BigDecimal kwhConsumed) {
        boolean electricVacancy = vacancyType == Type.ELETRICO;
        long minutes = Duration.between(start, end).toMinutes();

        long hours = 0;
        if (minutes > toleranceMinutes) {
            hours = (minutes + 59) / 60;                       // horas iniciadas (arredonda pra cima)
            if (electricVacancy) hours = Math.max(0, hours - freeHoursElectric);
        }

        BigDecimal costParking = pricePerHour.get(vehicleType)
                .multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal costCharging = (electricVacancy && kwhConsumed != null)
                ? kwhConsumed.multiply(pricePerKwh).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);

        return new Result(minutes, hours, costParking, costCharging, costParking.add(costCharging));
    }
}