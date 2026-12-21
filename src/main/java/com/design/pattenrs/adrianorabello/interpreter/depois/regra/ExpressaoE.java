package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;

/** Papel no padrão: NonterminalExpression (regra "termo := comparacao E comparacao"). */
public record ExpressaoE(Expressao esquerda, Expressao direita) implements Expressao {

    @Override
    public boolean interpretar(Carrinho contexto) {
        // Interpretação recursiva: delega aos filhos e combina os resultados.
        return esquerda.interpretar(contexto) && direita.interpretar(contexto);
    }

    @Override
    public String toString() {
        return "(" + esquerda + " E " + direita + ")";
    }
}
