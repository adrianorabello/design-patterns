package com.design.pattenrs.adrianorabello.visitor.depois.domain;

import com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo;

/**
 * Papel no padrão: Element.
 * Único método: aceitar um visitante. As análises NÃO moram aqui.
 */
public interface Ativo {

    <R> R aceitar(VisitanteDeAtivo<R> visitante);
}
