package com.design.pattenrs.adrianorabello.strategy;

import com.design.pattenrs.adrianorabello.strategy.impl.CalcularTaxaIGanhoCapitalStrategy;
import com.design.pattenrs.adrianorabello.strategy.impl.CalcularTaxaIOFStrategy;
import com.design.pattenrs.adrianorabello.strategy.impl.CalcularTaxaImpostoInternacionalStrategy;
import com.design.pattenrs.adrianorabello.strategy.impl.CalcularTaxaTransacaoStrategy;

import java.math.BigDecimal;
import java.util.Set;

public class CalculadorTaxa {

    static Set<TaxStrategy> strategies = Set.of(
            new CalcularTaxaIOFStrategy(),
            new CalcularTaxaIGanhoCapitalStrategy(),
            new CalcularTaxaTransacaoStrategy(),
            new CalcularTaxaImpostoInternacionalStrategy()
    );

    public BigDecimal calcularTaxa(OperacaoFinanceira operacaoFinanceira) {


//        return calcularTaxaStrategy(operacaoFinanceira);


        if(operacaoFinanceira.tipoOperacao().equals(TipoOperacaoFinanceira.IOF)){
           return new CalcularTaxaIOFStrategy().calcularTaxa(operacaoFinanceira.valor());

        }


        if(operacaoFinanceira.tipoOperacao().equals(TipoOperacaoFinanceira.GANHO_CAPITAL)){
            return operacaoFinanceira.valor().multiply(BigDecimal.valueOf(0.2)).setScale(2, BigDecimal.ROUND_HALF_UP);
        }


        if(operacaoFinanceira.tipoOperacao().equals(TipoOperacaoFinanceira.TAXA_TRANSACAO)){
            return operacaoFinanceira.valor().multiply(BigDecimal.valueOf(0.3)).setScale(2, BigDecimal.ROUND_HALF_UP);
        }

        if(operacaoFinanceira.tipoOperacao().equals(TipoOperacaoFinanceira.IMPOSTO_INTERNACIONAL)){
            return operacaoFinanceira.valor().multiply(BigDecimal.valueOf(0.4)).setScale(2, BigDecimal.ROUND_HALF_UP);
        }

        throw new IllegalArgumentException("Operação financeira não pode ser nula");

    }

    private BigDecimal calcularTaxaStrategy(OperacaoFinanceira operacaoFinanceira) {
        for (TaxStrategy strategy : strategies) {
            if (strategy.seAplica(operacaoFinanceira)) {
                return strategy.calcularTaxa(operacaoFinanceira.valor());
            }
        }
        throw new IllegalArgumentException("Operação financeira não pode ser nula");
    }
}
