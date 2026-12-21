package com.design.pattenrs.adrianorabello.visitor.depois.domain;

import com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo;
import java.math.BigDecimal;

/** Papel no padrão: ConcreteElement. */
public record Acao(String ticker, int quantidade, BigDecimal precoAtual, BigDecimal dividendYieldAnual) implements Ativo {

    public Acao {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (precoAtual.signum() < 0 || dividendYieldAnual.signum() < 0) {
            throw new IllegalArgumentException("Valores não podem ser negativos");
        }
    }

    // Double dispatch: o ativo "se apresenta" ao visitante com o próprio tipo concreto.
    @Override
    public <R> R aceitar(VisitanteDeAtivo<R> visitante) {
        return visitante.visitar(this);
    }
}
