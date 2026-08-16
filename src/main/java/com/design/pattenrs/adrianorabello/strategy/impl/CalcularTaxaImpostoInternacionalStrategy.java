package com.design.pattenrs.adrianorabello.strategy.impl;

import com.design.pattenrs.adrianorabello.strategy.OperacaoFinanceira;
import com.design.pattenrs.adrianorabello.strategy.TaxStrategy;
import com.design.pattenrs.adrianorabello.strategy.TipoOperacaoFinanceira;

public class CalcularTaxaImpostoInternacionalStrategy implements TaxStrategy {

    @Override
    public boolean seAplica(OperacaoFinanceira operacaoFinanceira) {
        return operacaoFinanceira.tipoOperacao().equals(TipoOperacaoFinanceira.IMPOSTO_INTERNACIONAL);
    }

    @Override
    public java.math.BigDecimal calcularTaxa(java.math.BigDecimal valor) {
        return valor.multiply(java.math.BigDecimal.valueOf(0.4)).setScale(2, java.math.BigDecimal.ROUND_HALF_UP);
    }
}
