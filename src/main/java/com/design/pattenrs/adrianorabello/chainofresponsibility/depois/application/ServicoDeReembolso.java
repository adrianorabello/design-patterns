package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.application;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao.CadeiaDeAprovacao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao.EtapaDeAprovacao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

/**
 * Papel no padrão: Client.
 * Envia a solicitação ao PRIMEIRO elo e não sabe quem vai decidir (desacoplamento remetente/receptor).
 */
public class ServicoDeReembolso {

    private final EtapaDeAprovacao cadeia;

    public ServicoDeReembolso() {
        this(CadeiaDeAprovacao.padrao());
    }

    public ServicoDeReembolso(EtapaDeAprovacao cadeia) {
        this.cadeia = cadeia;
    }

    public Decisao avaliar(SolicitacaoDeReembolso solicitacao) {
        return cadeia.avaliar(solicitacao);
    }
}
