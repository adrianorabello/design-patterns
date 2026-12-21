package com.design.pattenrs.adrianorabello.visitor.depois.visitante;

import com.design.pattenrs.adrianorabello.visitor.depois.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.FundoImobiliario;

import java.math.BigDecimal;

import static com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo.dinheiro;

/** Papel no padrão: ConcreteVisitor. Uma análise inteira, com cada caso numa classe só. */
public class CalculoDeValorDeMercado implements VisitanteDeAtivo<BigDecimal> {

    @Override
    public BigDecimal visitar(Acao acao) {
        return dinheiro(acao.precoAtual().multiply(BigDecimal.valueOf(acao.quantidade())));
    }

    @Override
    public BigDecimal visitar(Cdb cdb) {
        return dinheiro(cdb.valorAplicado());
    }

    @Override
    public BigDecimal visitar(FundoImobiliario fundo) {
        return dinheiro(fundo.precoDaCota().multiply(BigDecimal.valueOf(fundo.cotas())));
    }
}
