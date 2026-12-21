package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

import java.util.Optional;

/**
 * Papel no padrão: Handler.
 * Conhece apenas o PRÓXIMO elo. Tenta decidir; se não for com ele, repassa.
 */
public abstract class EtapaDeAprovacao {

    private EtapaDeAprovacao proxima;

    /** Encadeia o próximo elo e devolve ele, permitindo montar a cadeia de forma fluente. */
    public EtapaDeAprovacao seguidaDe(EtapaDeAprovacao proxima) {
        this.proxima = proxima;
        return proxima;
    }

    /** Algoritmo de repasse da cadeia: decide aqui ou empurra para o próximo. */
    public final Decisao avaliar(SolicitacaoDeReembolso solicitacao) {
        Optional<Decisao> decisao = tentarDecidir(solicitacao);
        if (decisao.isPresent()) {
            return decisao.get();               // este elo tratou: a cadeia para aqui
        }
        if (proxima == null) {
            throw new IllegalStateException("Nenhuma etapa da cadeia decidiu a solicitação");
        }
        return proxima.avaliar(solicitacao);    // não é comigo: passa adiante
    }

    /** Cada ConcreteHandler responde: "decido (Optional com valor)" ou "não é comigo (vazio)". */
    protected abstract Optional<Decisao> tentarDecidir(SolicitacaoDeReembolso solicitacao);
}
