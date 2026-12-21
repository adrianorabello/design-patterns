package com.design.pattenrs.adrianorabello.visitor.depois.visitante;

import com.design.pattenrs.adrianorabello.visitor.depois.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.FundoImobiliario;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Papel no padrão: Visitor.
 * Um método por tipo de elemento. Se um visitante esquecer algum tipo, o código NÃO compila.
 *
 * @param <R> tipo do resultado da análise (BigDecimal, String, Risco…)
 */
public interface VisitanteDeAtivo<R> {

    R visitar(Acao acao);

    R visitar(Cdb cdb);

    R visitar(FundoImobiliario fundo);

    static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_EVEN);
    }
}
