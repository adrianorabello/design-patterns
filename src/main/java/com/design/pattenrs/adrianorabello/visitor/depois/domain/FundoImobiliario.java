package com.design.pattenrs.adrianorabello.visitor.depois.domain;

import com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo;
import java.math.BigDecimal;

/** Papel no padrão: ConcreteElement. */
public record FundoImobiliario(String ticker, int cotas, BigDecimal precoDaCota, BigDecimal rendimentoMensalPorCota)
        implements Ativo {

    public FundoImobiliario {
        if (cotas <= 0) {
            throw new IllegalArgumentException("Cotas devem ser maiores que zero");
        }
        if (precoDaCota.signum() < 0 || rendimentoMensalPorCota.signum() < 0) {
            throw new IllegalArgumentException("Valores não podem ser negativos");
        }
    }

    // Double dispatch: o ativo "se apresenta" ao visitante com o próprio tipo concreto.
    @Override
    public <R> R aceitar(VisitanteDeAtivo<R> visitante) {
        return visitante.visitar(this);
    }
}
