package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Categoria;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

import java.util.Optional;

/**
 * Papel no padrão: ConcreteHandler.
 * NOVA DEMANDA: uma regra nova é um elo novo. Nenhuma outra etapa foi alterada.
 */
public class VerificacaoDeCompliance extends EtapaDeAprovacao {

    @Override
    protected Optional<Decisao> tentarDecidir(SolicitacaoDeReembolso solicitacao) {
        if (solicitacao.internacional() && solicitacao.categoria() == Categoria.OUTROS) {
            return Optional.of(Decisao.rejeitado("Compliance", "Categoria não permitida em viagens internacionais"));
        }
        return Optional.empty();
    }
}
