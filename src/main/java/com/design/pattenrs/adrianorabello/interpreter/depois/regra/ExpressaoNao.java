package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;

/**
 * Papel no padrão: NonterminalExpression.
 * NOVA DEMANDA: operador NAO. Uma classe nova; as outras expressões não mudaram.
 */
public record ExpressaoNao(Expressao negada) implements Expressao {

    @Override
    public boolean interpretar(Carrinho contexto) {
        return !negada.interpretar(contexto);
    }

    @Override
    public String toString() {
        return "NAO " + negada;
    }
}
