package com.design.pattenrs.adrianorabello.decorator.depois.tarifa;

import com.design.pattenrs.adrianorabello.decorator.depois.domain.Recibo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Papel no padrão: Component.
 * Interface comum à tarifa base e a TODOS os adicionais: é o que permite empilhá-los.
 */
public interface Tarifa {

    BigDecimal valor();

    List<String> itensDoRecibo();

    default Recibo recibo() {
        return new Recibo(valor().setScale(2, RoundingMode.HALF_EVEN), itensDoRecibo());
    }
}
