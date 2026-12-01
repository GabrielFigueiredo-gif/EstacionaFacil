package com.estaciona.smart;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.infra.ParkingProperties;
import com.estaciona.smart.services.CalculadoraDeValor;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraDeValorTest {

    // tolerância 15 min, moto 3,00/h, carro 5,00/h, elétrico 5,00/h, 1 h grátis na elétrica, 2,00/kWh
    private final CalculadoraDeValor calculadora = new CalculadoraDeValor(
            new ParkingProperties(
                    Duration.ofMinutes(15),
                    1,
                    new BigDecimal("2.00"),
                    Map.of(Type.MOTO, new BigDecimal("3.00"),
                            Type.CONVENCIONAL, new BigDecimal("5.00"),
                            Type.ELETRICO, new BigDecimal("5.00")
                    )
            )
            );

    private final LocalDateTime inicio = LocalDateTime.of(2026, 1, 1, 10, 0);

    private CalculadoraDeValor.Result calcular(long minutos, Type veiculo, Type vaga, String kwh) {
        BigDecimal consumo = (kwh == null) ? null : new BigDecimal(kwh);
        return calculadora.calcular(inicio, inicio.plusMinutes(minutos), veiculo, vaga, consumo);
    }

    @Test
    void ate10MinutosNaoCobra() {
        var r = calcular(10, Type.CONVENCIONAL, Type.CONVENCIONAL, null);
        assertEquals(0, r.chargedHours());
        assertEquals(new BigDecimal("0.00"), r.total());
    }

    @Test
    void noLimiteDaToleranciaNaoCobra() {
        var r = calcular(15, Type.CONVENCIONAL, Type.CONVENCIONAL, null);
        assertEquals(new BigDecimal("0.00"), r.total());
    }

    @Test
    void com16MinutosCobraUmaHora() {
        var r = calcular(16, Type.CONVENCIONAL, Type.CONVENCIONAL, null);
        assertEquals(1, r.chargedHours());
        assertEquals(new BigDecimal("5.00"), r.total());
    }

    @Test
    void com61MinutosCobraDuasHoras() {
        var r = calcular(61, Type.CONVENCIONAL, Type.CONVENCIONAL, null);
        assertEquals(2, r.chargedHours());
        assertEquals(new BigDecimal("10.00"), r.total());
    }

    @Test
    void motoUsaPrecoDeMoto() {
        var r = calcular(61, Type.MOTO, Type.MOTO, null);
        assertEquals(new BigDecimal("6.00"), r.total());
    }

    @Test
    void vagaEletricaDescontaHoraGratisECobraCarregamento() {
        var r = calcular(61, Type.ELETRICO, Type.ELETRICO, "10");
        assertEquals(1, r.chargedHours());
        assertEquals(new BigDecimal("5.00"), r.costParking());
        assertEquals(new BigDecimal("20.00"), r.costCharging());
        assertEquals(new BigDecimal("25.00"), r.total());
    }
    @Test
    void eletricoEmVagaComumNaoCobraCarregamento() {
        var r = calcular(61, Type.ELETRICO, Type.CONVENCIONAL, null);
        assertEquals(new BigDecimal("0.00"), r.costCharging());
        assertEquals(new BigDecimal("10.00"), r.total());
    }
}