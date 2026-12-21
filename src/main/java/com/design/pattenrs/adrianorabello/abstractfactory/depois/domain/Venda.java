package com.design.pattenrs.adrianorabello.abstractfactory.depois.domain;

import java.math.BigDecimal;

public record Venda(String cliente, BigDecimal valor) {

    public Venda {
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor da venda deve ser maior que zero");
        }
    }
}
