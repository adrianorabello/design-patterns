package com.design.pattenrs.adrianorabello.adapter.depois.domain;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public record Remessa(String cepOrigem, String cepDestino, BigDecimal pesoKg) {

    private static final Pattern FORMATO_CEP = Pattern.compile("\\d{5}-\\d{3}");

    public Remessa {
        if (cepOrigem == null || !FORMATO_CEP.matcher(cepOrigem).matches()) {
            throw new IllegalArgumentException("CEP de origem inválido: " + cepOrigem);
        }
        if (cepDestino == null || !FORMATO_CEP.matcher(cepDestino).matches()) {
            throw new IllegalArgumentException("CEP de destino inválido: " + cepDestino);
        }
        if (pesoKg == null || pesoKg.signum() <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero");
        }
    }
}
