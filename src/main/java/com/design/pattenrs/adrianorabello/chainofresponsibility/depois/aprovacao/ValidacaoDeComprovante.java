package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

import java.util.Optional;

/** Papel no padrão: ConcreteHandler. Rejeita sem comprovante; caso contrário, repassa. */
public class ValidacaoDeComprovante extends EtapaDeAprovacao {

    @Override
    protected Optional<Decisao> tentarDecidir(SolicitacaoDeReembolso solicitacao) {
        if (!solicitacao.temComprovante()) {
            return Optional.of(Decisao.rejeitado("Validação", "Comprovante obrigatório"));
        }
        return Optional.empty();
    }
}
