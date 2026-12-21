package com.design.pattenrs.adrianorabello.facade.depois.canal;

import com.design.pattenrs.adrianorabello.facade.depois.domain.ContaAberta;
import com.design.pattenrs.adrianorabello.facade.depois.domain.SolicitacaoDeConta;
import com.design.pattenrs.adrianorabello.facade.depois.facade.AberturaDeContaFacade;

/**
 * Papel no padrão: Client da Facade.
 * Depende só da fachada, sem nenhum import de infra. Toda a orquestração saiu daqui.
 */
public class InternetBanking {

    private final AberturaDeContaFacade abertura;

    public InternetBanking(AberturaDeContaFacade abertura) {
        this.abertura = abertura;
    }

    public ContaAberta abrirConta(SolicitacaoDeConta solicitacao) {
        return abertura.abrirConta(solicitacao);
    }
}
