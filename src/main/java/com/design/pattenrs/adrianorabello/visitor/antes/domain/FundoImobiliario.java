package com.design.pattenrs.adrianorabello.visitor.antes.domain;

import java.math.BigDecimal;

public record FundoImobiliario(String ticker, int cotas, BigDecimal precoDaCota, BigDecimal rendimentoMensalPorCota)
        implements Ativo {

    public FundoImobiliario {
        if (cotas <= 0) {
            throw new IllegalArgumentException("Cotas devem ser maiores que zero");
        }
        if (precoDaCota.signum() < 0 || rendimentoMensalPorCota.signum() < 0) {
            throw new IllegalArgumentException("Valores não podem ser negativos");
        }
    }
}
