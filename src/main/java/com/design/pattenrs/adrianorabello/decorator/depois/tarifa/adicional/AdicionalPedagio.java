package com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional;

import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.Tarifa;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Papel no padrão: ConcreteDecorator. Soma o pedágio ao valor da tarifa envolvida. */
public class AdicionalPedagio extends AdicionalDeTarifa {

    private final BigDecimal pedagio;

    public AdicionalPedagio(Tarifa envolvida, BigDecimal pedagio) {
        super(envolvida);
        if (pedagio == null || pedagio.signum() < 0) {
            throw new IllegalArgumentException("Pedágio não pode ser negativo");
        }
        this.pedagio = pedagio;
    }

    @Override
    public BigDecimal valor() {
        return envolvida.valor().add(pedagio); // delega e depois acrescenta
    }

    @Override
    protected String descricao() {
        return "Pedágio: " + pedagio.setScale(2, RoundingMode.HALF_EVEN).toPlainString();
    }
}
