package com.design.pattenrs.adrianorabello.bridge.depois.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Venda(String produto, int quantidade, BigDecimal valorUnitario) {

    public BigDecimal total() {
        return valorUnitario.multiply(BigDecimal.valueOf(quantidade)).setScale(2, RoundingMode.HALF_EVEN);
    }
}
