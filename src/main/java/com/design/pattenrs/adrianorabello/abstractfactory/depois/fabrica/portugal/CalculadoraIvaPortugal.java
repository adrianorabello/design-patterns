package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.portugal;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteProduct (imposto de Portugal). */
public class CalculadoraIvaPortugal implements CalculadoraDeImposto {

    private static final BigDecimal ALIQUOTA = new BigDecimal("0.23");

    @Override
    public String nome() {
        return "IVA";
    }

    @Override
    public BigDecimal aliquota() {
        return ALIQUOTA;
    }
}
