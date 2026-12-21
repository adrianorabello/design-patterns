package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.mexico;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteProduct (imposto do México). */
public class CalculadoraIvaMexico implements CalculadoraDeImposto {

    private static final BigDecimal ALIQUOTA = new BigDecimal("0.16");

    @Override
    public String nome() {
        return "IVA";
    }

    @Override
    public BigDecimal aliquota() {
        return ALIQUOTA;
    }
}
