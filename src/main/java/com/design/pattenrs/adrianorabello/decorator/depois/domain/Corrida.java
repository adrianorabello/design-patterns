package com.design.pattenrs.adrianorabello.decorator.depois.domain;

import java.math.BigDecimal;

public record Corrida(BigDecimal distanciaKm, int duracaoMinutos) {

    public Corrida {
        if (distanciaKm == null || distanciaKm.signum() <= 0) {
            throw new IllegalArgumentException("Distância deve ser maior que zero");
        }
        if (duracaoMinutos <= 0) {
            throw new IllegalArgumentException("Duração deve ser maior que zero");
        }
    }
}
