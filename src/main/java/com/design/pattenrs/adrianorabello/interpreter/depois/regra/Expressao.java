package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;

/**
 * Papel no padrão: AbstractExpression.
 * Todo nó da árvore (terminal ou não) sabe se interpretar dado um contexto.
 */
public interface Expressao {

    boolean interpretar(Carrinho contexto);
}
