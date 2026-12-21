package com.design.pattenrs.adrianorabello.memento.depois.domain;

import java.math.BigDecimal;

/** NOVA DEMANDA: escolha de rodas. */
public enum Rodas {
    ARO_16("0"),
    ARO_18("3000");

    private final BigDecimal acrescimo;

    Rodas(String acrescimo) {
        this.acrescimo = new BigDecimal(acrescimo);
    }

    public BigDecimal acrescimo() {
        return acrescimo;
    }
}
