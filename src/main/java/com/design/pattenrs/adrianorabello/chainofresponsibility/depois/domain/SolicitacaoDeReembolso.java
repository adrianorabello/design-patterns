package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain;

import java.math.BigDecimal;

public record SolicitacaoDeReembolso(String colaborador, BigDecimal valor, Categoria categoria,
                                     boolean internacional, boolean temComprovante) {

    public SolicitacaoDeReembolso {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
    }
}
