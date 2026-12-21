package com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional;

import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.Tarifa;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteDecorator. */
public class AdicionalPet extends AdicionalDeTarifa {

    private static final BigDecimal TAXA_PET = new BigDecimal("8.00");

    public AdicionalPet(Tarifa envolvida) {
        super(envolvida);
    }

    @Override
    public BigDecimal valor() {
        return envolvida.valor().add(TAXA_PET);
    }

    @Override
    protected String descricao() {
        return "Pet: " + TAXA_PET.toPlainString();
    }
}
