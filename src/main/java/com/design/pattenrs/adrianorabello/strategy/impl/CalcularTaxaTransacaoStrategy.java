package com.design.pattenrs.adrianorabello.strategy.impl;

import com.design.pattenrs.adrianorabello.strategy.OperacaoFinanceira;
import com.design.pattenrs.adrianorabello.strategy.TaxStrategy;
import com.design.pattenrs.adrianorabello.strategy.TipoOperacaoFinanceira;

public class CalcularTaxaTransacaoStrategy implements TaxStrategy {

    @Override
    public boolean seAplica(OperacaoFinanceira operacaoFinanceira) {
        return operacaoFinanceira.tipoOperacao().equals(TipoOperacaoFinanceira.TAXA_TRANSACAO);
    }

    @Override
    public java.math.BigDecimal calcularTaxa(java.math.BigDecimal valor) {
        return valor.multiply(java.math.BigDecimal.valueOf(0.3)).setScale(2, java.math.BigDecimal.ROUND_HALF_UP);
    }
}
