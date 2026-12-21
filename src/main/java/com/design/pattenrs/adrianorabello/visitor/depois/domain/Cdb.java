package com.design.pattenrs.adrianorabello.visitor.depois.domain;

import com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo;
import java.math.BigDecimal;

/** Papel no padrão: ConcreteElement. */
public record Cdb(String banco, BigDecimal valorAplicado, BigDecimal taxaAnual) implements Ativo {

    public Cdb {
        if (valorAplicado.signum() <= 0 || taxaAnual.signum() < 0) {
            throw new IllegalArgumentException("Valores inválidos para o CDB");
        }
    }

    // Double dispatch: o ativo "se apresenta" ao visitante com o próprio tipo concreto.
    @Override
    public <R> R aceitar(VisitanteDeAtivo<R> visitante) {
        return visitante.visitar(this);
    }
}
