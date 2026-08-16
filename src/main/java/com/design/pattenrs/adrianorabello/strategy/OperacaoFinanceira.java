package com.design.pattenrs.adrianorabello.strategy;

import java.math.BigDecimal;

public class OperacaoFinanceira {

    private BigDecimal valor;
    private TipoOperacaoFinanceira tipoOperacao;

    public OperacaoFinanceira(BigDecimal valor, TipoOperacaoFinanceira tipoOperacao) {
        this.valor = valor;
        this.tipoOperacao = tipoOperacao;
        validarOperacaoFinanceira();
    }

    private void validarOperacaoFinanceira() {
        if (valor == null || tipoOperacao == null) {
            throw new IllegalArgumentException("Operação financeira não pode ser nula");
        }
    }

    public BigDecimal valor() {
        return valor;
    }

    public TipoOperacaoFinanceira tipoOperacao() {
        return tipoOperacao;
    }

}
