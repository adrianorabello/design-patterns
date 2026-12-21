package com.design.pattenrs.adrianorabello.facade.depois.infra;

import java.math.BigDecimal;

/** Subsistema: emissor de cartões (simulado). Devolve os 4 últimos dígitos do cartão emitido. */
public class EmissorDeCartao {

    private int sequencial;

    public String emitir(String numeroDaConta, BigDecimal limite) {
        return String.format("%04d", ++sequencial);
    }
}
