package com.design.pattenrs.adrianorabello.decorator.depois.tarifa;

import com.design.pattenrs.adrianorabello.decorator.depois.domain.Corrida;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Papel no padrão: ConcreteComponent. É o "miolo" que os decoradores vão envolver. */
public class TarifaBase implements Tarifa {

    private static final BigDecimal BANDEIRADA = new BigDecimal("5.00");
    private static final BigDecimal POR_KM = new BigDecimal("1.80");
    private static final BigDecimal POR_MINUTO = new BigDecimal("0.35");

    private final Corrida corrida;

    public TarifaBase(Corrida corrida) {
        this.corrida = corrida;
    }

    @Override
    public BigDecimal valor() {
        return BANDEIRADA
                .add(POR_KM.multiply(corrida.distanciaKm()))
                .add(POR_MINUTO.multiply(BigDecimal.valueOf(corrida.duracaoMinutos())));
    }

    @Override
    public List<String> itensDoRecibo() {
        return List.of("Corrida base: " + valor().setScale(2, RoundingMode.HALF_EVEN).toPlainString());
    }
}
