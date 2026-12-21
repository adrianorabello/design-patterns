package com.design.pattenrs.adrianorabello.memento.depois.domain;

import java.math.BigDecimal;

public enum Opcional {
    MULTIMIDIA("3500"),
    TETO_SOLAR("6000"),
    BANCOS_DE_COURO("4000");

    private final BigDecimal acrescimo;

    Opcional(String acrescimo) {
        this.acrescimo = new BigDecimal(acrescimo);
    }

    public BigDecimal acrescimo() {
        return acrescimo;
    }
}
