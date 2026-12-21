package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.brasil;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteProduct (imposto do Brasil). */
public class CalculadoraIcms implements CalculadoraDeImposto {

    private static final BigDecimal ALIQUOTA = new BigDecimal("0.18");

    @Override
    public String nome() {
        return "ICMS";
    }

    @Override
    public BigDecimal aliquota() {
        return ALIQUOTA;
    }
}
