package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Papel no padrão: AbstractProduct (produto A da família fiscal). */
public interface CalculadoraDeImposto {

    String nome();

    BigDecimal aliquota();

    // Comportamento comum a toda a família; cada país só informa nome e alíquota.
    default BigDecimal calcular(BigDecimal valor) {
        return valor.multiply(aliquota()).setScale(2, RoundingMode.HALF_EVEN);
    }
}
