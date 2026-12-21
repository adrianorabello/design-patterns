package com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional;

import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.Tarifa;

import java.math.BigDecimal;

/**
 * Papel no padrão: ConcreteDecorator.
 * Multiplica TUDO o que está dentro dele, então a posição na pilha define o resultado.
 */
public class TarifaDinamica extends AdicionalDeTarifa {

    private final BigDecimal fator;

    public TarifaDinamica(Tarifa envolvida, BigDecimal fator) {
        super(envolvida);
        if (fator == null || fator.compareTo(BigDecimal.ONE) < 0 || fator.compareTo(new BigDecimal("3.0")) > 0) {
            throw new IllegalArgumentException("Fator dinâmico deve estar entre 1.0 e 3.0");
        }
        this.fator = fator;
    }

    @Override
    public BigDecimal valor() {
        return envolvida.valor().multiply(fator);
    }

    @Override
    protected String descricao() {
        return "Dinâmica x" + fator.stripTrailingZeros().toPlainString();
    }
}
