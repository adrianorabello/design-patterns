package com.design.pattenrs.adrianorabello.facade.antes.canal;

import com.design.pattenrs.adrianorabello.facade.antes.domain.AberturaRecusadaException;
import com.design.pattenrs.adrianorabello.facade.antes.domain.ContaAberta;
import com.design.pattenrs.adrianorabello.facade.antes.domain.SolicitacaoDeConta;
import com.design.pattenrs.adrianorabello.facade.antes.infra.BureauDeCredito;
import com.design.pattenrs.adrianorabello.facade.antes.infra.CoreBancario;
import com.design.pattenrs.adrianorabello.facade.antes.infra.EmissorDeCartao;
import com.design.pattenrs.adrianorabello.facade.antes.infra.NotificadorDeEmail;

import java.math.BigDecimal;

/**
 * Canal InternetBanking, versão "sem padrão".
 * DOR: este canal conhece os 4 subsistemas e a ordem certa de chamá-los.
 * A MESMA orquestração está copiada no outro canal.
 */
public class InternetBanking {

    private final BureauDeCredito bureau;
    private final CoreBancario core;
    private final EmissorDeCartao emissor;
    private final NotificadorDeEmail notificador;

    public InternetBanking(BureauDeCredito bureau, CoreBancario core, EmissorDeCartao emissor, NotificadorDeEmail notificador) {
        this.bureau = bureau;
        this.core = core;
        this.emissor = emissor;
        this.notificador = notificador;
    }

    public ContaAberta abrirConta(SolicitacaoDeConta solicitacao) {
        int score = bureau.consultarScore(solicitacao.cpf());
        if (score < 400) {
            throw new AberturaRecusadaException("Score insuficiente: " + score);
        }

        String conta = core.criarConta(solicitacao.cpf(), solicitacao.nome());

        // DOR: regra de negócio (limite por score) duplicada em cada canal.
        BigDecimal limite;
        if (score >= 800) {
            limite = new BigDecimal("5000.00");
        } else if (score >= 600) {
            limite = new BigDecimal("2000.00");
        } else {
            limite = new BigDecimal("500.00");
        }
        String finalDoCartao = emissor.emitir(conta, limite);

        notificador.enviar(solicitacao.email(), "Olá " + solicitacao.nome() + ", sua conta " + conta + " está pronta!");

        return new ContaAberta(conta, finalDoCartao, limite);
    }
}
