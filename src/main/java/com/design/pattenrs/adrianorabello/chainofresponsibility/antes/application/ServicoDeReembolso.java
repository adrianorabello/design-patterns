package com.design.pattenrs.adrianorabello.chainofresponsibility.antes.application;

import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.domain.SolicitacaoDeReembolso;

import java.math.BigDecimal;

/**
 * Versão "sem padrão": a política inteira numa escada de if/else.
 */
public class ServicoDeReembolso {

    public Decisao avaliar(SolicitacaoDeReembolso solicitacao) {
        BigDecimal valor = solicitacao.valor();

        // DOR: validações, alçadas e limites de áreas diferentes, tudo no mesmo método.
        // A ORDEM das regras existe só na ordem dos if.
        if (!solicitacao.temComprovante()) {
            return Decisao.rejeitado("Validação", "Comprovante obrigatório");
        } else if (valor.compareTo(new BigDecimal("100.00")) <= 0) {
            return Decisao.aprovado("Aprovação automática");
        } else if (valor.compareTo(new BigDecimal("1000.00")) <= 0) {
            return Decisao.aprovado("Gestor");
        } else if (valor.compareTo(new BigDecimal("5000.00")) <= 0) {
            return Decisao.aprovado("Diretor");
        } else if (valor.compareTo(new BigDecimal("20000.00")) <= 0) {
            return Decisao.aprovado("CFO");
        } else {
            // DOR: a próxima regra (compliance) terá que ser encaixada no meio desta escada.
            return Decisao.rejeitado("Política de reembolso", "Valor acima do limite de reembolso");
        }
    }
}
