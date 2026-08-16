package com.design.pattenrs.adrianorabello.strategy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CalculadorTaxaTest{


    CalculadorTaxa underTest = new CalculadorTaxa();



    @Test
    void calcularTaxaParaTipoOperacaoFinanceiraIOF() {

        assertEquals(new java.math.BigDecimal("10.00"), underTest.calcularTaxa(criarOperacao(TipoOperacaoFinanceira.IOF)));

    }

    @Test
    void calcularTaxaParaTipoOperacaoFinanceiraGanhoCapital() {
        assertEquals(new java.math.BigDecimal("20.00"), underTest.calcularTaxa(criarOperacao(TipoOperacaoFinanceira.GANHO_CAPITAL)));
    }

    @Test
    void calcularTaxaParaTipoOperacaoFinanceiraTaxaTransacao() {
        assertEquals(new java.math.BigDecimal("30.00"), underTest.calcularTaxa(criarOperacao(TipoOperacaoFinanceira.TAXA_TRANSACAO)));
    }

    @Test
    void calcularTaxaParaTipoOperacaoFinanceiraImpostoInternacional() {
        assertEquals(new java.math.BigDecimal("40.00"), underTest.calcularTaxa(criarOperacao(TipoOperacaoFinanceira.IMPOSTO_INTERNACIONAL)));
    }


    private OperacaoFinanceira criarOperacao(TipoOperacaoFinanceira tipoOperacaoFinanceira){
        return new OperacaoFinanceira(new java.math.BigDecimal("100.00"), tipoOperacaoFinanceira);
    }
}
