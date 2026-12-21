package com.design.pattenrs.adrianorabello.visitor.antes.domain;

import java.math.BigDecimal;

public record Acao(String ticker, int quantidade, BigDecimal precoAtual, BigDecimal dividendYieldAnual) implements Ativo {

    public Acao {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (precoAtual.signum() < 0 || dividendYieldAnual.signum() < 0) {
            throw new IllegalArgumentException("Valores não podem ser negativos");
        }
    }
}
