package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Papel no padrão: ConcreteHandler, reutilizável para cada alçada (Gestor, Diretor, CFO).
 * Aprova até o seu limite; acima dele, repassa para a próxima alçada.
 */
public class AprovacaoPorAlcada extends EtapaDeAprovacao {

    private final String responsavel;
    private final BigDecimal limite;

    public AprovacaoPorAlcada(String responsavel, BigDecimal limite) {
        this.responsavel = responsavel;
        this.limite = limite;
    }

    @Override
    protected Optional<Decisao> tentarDecidir(SolicitacaoDeReembolso solicitacao) {
        if (solicitacao.valor().compareTo(limite) <= 0) {
            return Optional.of(Decisao.aprovado(responsavel));
        }
        return Optional.empty();
    }
}
