package com.design.pattenrs.adrianorabello.interpreter.antes.domain;

import java.math.BigDecimal;

/** Valores das variáveis que as regras podem consultar. */
public record Carrinho(BigDecimal total, String categoria, String cliente, int itens) {
}
