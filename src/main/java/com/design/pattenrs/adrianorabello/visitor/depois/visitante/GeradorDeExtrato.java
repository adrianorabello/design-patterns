package com.design.pattenrs.adrianorabello.visitor.depois.visitante;

import com.design.pattenrs.adrianorabello.visitor.depois.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.FundoImobiliario;

import static com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo.dinheiro;

/** Papel no padrão: ConcreteVisitor. Gera texto em vez de números: o resultado é genérico (R). */
public class GeradorDeExtrato implements VisitanteDeAtivo<String> {

    private final CalculoDeValorDeMercado valorDeMercado = new CalculoDeValorDeMercado();

    @Override
    public String visitar(Acao acao) {
        return "Ação " + acao.ticker() + ": " + acao.quantidade() + " x R$ " + dinheiro(acao.precoAtual())
                + " = R$ " + acao.aceitar(valorDeMercado);
    }

    @Override
    public String visitar(Cdb cdb) {
        return "CDB " + cdb.banco() + ": aplicado R$ " + dinheiro(cdb.valorAplicado()) + " a "
                + cdb.taxaAnual().movePointRight(2).stripTrailingZeros().toPlainString() + "% a.a.";
    }

    @Override
    public String visitar(FundoImobiliario fundo) {
        return "FII " + fundo.ticker() + ": " + fundo.cotas() + " cotas x R$ " + dinheiro(fundo.precoDaCota())
                + " = R$ " + fundo.aceitar(valorDeMercado);
    }
}
