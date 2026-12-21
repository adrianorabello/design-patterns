package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao;

import java.math.BigDecimal;

/**
 * Monta a cadeia. A ORDEM da política, que no antes estava escondida nos if, fica explícita aqui.
 */
public final class CadeiaDeAprovacao {

    private CadeiaDeAprovacao() {
    }

    /** Política vigente, já com a nova demanda (compliance) logo após a validação. */
    public static EtapaDeAprovacao padrao() {
        EtapaDeAprovacao primeira = new ValidacaoDeComprovante();
        primeira.seguidaDe(new VerificacaoDeCompliance())
                .seguidaDe(new AprovacaoAutomatica())
                .seguidaDe(new AprovacaoPorAlcada("Gestor", new BigDecimal("1000.00")))
                .seguidaDe(new AprovacaoPorAlcada("Diretor", new BigDecimal("5000.00")))
                .seguidaDe(new AprovacaoPorAlcada("CFO", new BigDecimal("20000.00")))
                .seguidaDe(new PoliticaDeReembolso());
        return primeira;
    }
}
