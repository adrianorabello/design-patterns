package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

import java.util.Optional;

/** Papel no padrão: ConcreteHandler terminal. Garante que ninguém "cai para fora" da cadeia. */
public class PoliticaDeReembolso extends EtapaDeAprovacao {

    @Override
    protected Optional<Decisao> tentarDecidir(SolicitacaoDeReembolso solicitacao) {
        return Optional.of(Decisao.rejeitado("Política de reembolso", "Valor acima do limite de reembolso"));
    }
}
