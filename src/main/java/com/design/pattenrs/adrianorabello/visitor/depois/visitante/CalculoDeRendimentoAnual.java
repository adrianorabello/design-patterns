package com.design.pattenrs.adrianorabello.visitor.depois.visitante;

import com.design.pattenrs.adrianorabello.visitor.depois.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.FundoImobiliario;

import java.math.BigDecimal;

import static com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo.dinheiro;

/** Papel no padrão: ConcreteVisitor. Reaproveita outro visitante (valor de mercado) para ações. */
public class CalculoDeRendimentoAnual implements VisitanteDeAtivo<BigDecimal> {

    private final CalculoDeValorDeMercado valorDeMercado = new CalculoDeValorDeMercado();

    @Override
    public BigDecimal visitar(Acao acao) {
        return dinheiro(acao.aceitar(valorDeMercado).multiply(acao.dividendYieldAnual()));
    }

    @Override
    public BigDecimal visitar(Cdb cdb) {
        return dinheiro(cdb.valorAplicado().multiply(cdb.taxaAnual()));
    }

    @Override
    public BigDecimal visitar(FundoImobiliario fundo) {
        return dinheiro(fundo.rendimentoMensalPorCota().multiply(BigDecimal.valueOf(fundo.cotas() * 12L)));
    }
}
