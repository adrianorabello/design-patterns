package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;

/** Papel no padrão: NonterminalExpression (regra "regra := termo OU termo"). */
public record ExpressaoOu(Expressao esquerda, Expressao direita) implements Expressao {

    @Override
    public boolean interpretar(Carrinho contexto) {
        return esquerda.interpretar(contexto) || direita.interpretar(contexto);
    }

    @Override
    public String toString() {
        return "(" + esquerda + " OU " + direita + ")";
    }
}
