package com.design.pattenrs.adrianorabello.interpreter.depois.domain;

import java.math.BigDecimal;

/** Papel no padrão: Context. Valores das variáveis que as regras podem consultar. */
public record Carrinho(BigDecimal total, String categoria, String cliente, int itens) {
}
