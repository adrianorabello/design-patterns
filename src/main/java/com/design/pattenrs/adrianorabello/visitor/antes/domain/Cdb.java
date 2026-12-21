package com.design.pattenrs.adrianorabello.visitor.antes.domain;

import java.math.BigDecimal;

public record Cdb(String banco, BigDecimal valorAplicado, BigDecimal taxaAnual) implements Ativo {

    public Cdb {
        if (valorAplicado.signum() <= 0 || taxaAnual.signum() < 0) {
            throw new IllegalArgumentException("Valores inválidos para o CDB");
        }
    }
}
