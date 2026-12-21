package com.design.pattenrs.adrianorabello.memento.depois.domain;

import java.math.BigDecimal;

public enum Cor {
    BRANCO("0"),
    VERMELHO("0"),
    PRATA("2500"),
    PRETO("2500");

    private final BigDecimal acrescimo;

    Cor(String acrescimo) {
        this.acrescimo = new BigDecimal(acrescimo);
    }

    public BigDecimal acrescimo() {
        return acrescimo;
    }
}
