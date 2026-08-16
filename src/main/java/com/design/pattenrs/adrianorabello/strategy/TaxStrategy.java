package com.design.pattenrs.adrianorabello.strategy;

import java.math.BigDecimal;

public interface TaxStrategy {

    boolean seAplica(OperacaoFinanceira operacaoFinanceira);
    BigDecimal calcularTaxa(BigDecimal valor);
}
