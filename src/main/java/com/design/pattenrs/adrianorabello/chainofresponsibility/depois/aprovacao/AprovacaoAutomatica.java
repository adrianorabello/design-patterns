package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

import java.math.BigDecimal;
import java.util.Optional;

/** Papel no padrão: ConcreteHandler. */
public class AprovacaoAutomatica extends EtapaDeAprovacao {

    private static final BigDecimal LIMITE = new BigDecimal("100.00");

    @Override
    protected Optional<Decisao> tentarDecidir(SolicitacaoDeReembolso solicitacao) {
        if (solicitacao.valor().compareTo(LIMITE) <= 0) {
            return Optional.of(Decisao.aprovado("Aprovação automática"));
        }
        return Optional.empty();
    }
}
