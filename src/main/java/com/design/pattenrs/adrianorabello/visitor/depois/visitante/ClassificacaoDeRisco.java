package com.design.pattenrs.adrianorabello.visitor.depois.visitante;

import com.design.pattenrs.adrianorabello.visitor.depois.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.FundoImobiliario;

/**
 * Papel no padrão: ConcreteVisitor.
 * NOVA DEMANDA: uma análise nova é um visitante novo. Acao, Cdb e FundoImobiliario não mudaram.
 */
public class ClassificacaoDeRisco implements VisitanteDeAtivo<Risco> {

    @Override
    public Risco visitar(Acao acao) {
        return Risco.ALTO;
    }

    @Override
    public Risco visitar(Cdb cdb) {
        return Risco.BAIXO;
    }

    @Override
    public Risco visitar(FundoImobiliario fundo) {
        return Risco.MEDIO;
    }
}
