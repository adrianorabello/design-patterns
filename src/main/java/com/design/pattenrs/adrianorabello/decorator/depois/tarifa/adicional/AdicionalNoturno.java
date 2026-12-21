package com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional;

import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.Tarifa;

import java.math.BigDecimal;

/**
 * Papel no padrão: ConcreteDecorator.
 * NOVA DEMANDA: +20% para corridas noturnas. Uma classe nova; nenhuma existente foi alterada.
 */
public class AdicionalNoturno extends AdicionalDeTarifa {

    private static final BigDecimal ACRESCIMO = new BigDecimal("1.20");

    public AdicionalNoturno(Tarifa envolvida) {
        super(envolvida);
    }

    @Override
    public BigDecimal valor() {
        return envolvida.valor().multiply(ACRESCIMO);
    }

    @Override
    protected String descricao() {
        return "Noturno +20%";
    }
}
