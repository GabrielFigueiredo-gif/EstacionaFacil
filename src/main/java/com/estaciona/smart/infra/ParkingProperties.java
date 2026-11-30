package com.estaciona.smart.infra;

import com.estaciona.smart.entities.Type;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

@ConfigurationProperties(prefix = "parking")
public record ParkingProperties(
        Duration tolerance,
        long freeHours,
        BigDecimal priceperKwh,
        Map<Type, BigDecimal> hourlyRate
) {}
