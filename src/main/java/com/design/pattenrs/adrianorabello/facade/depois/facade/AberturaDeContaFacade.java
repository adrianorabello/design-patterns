package com.design.pattenrs.adrianorabello.facade.depois.facade;

import com.design.pattenrs.adrianorabello.facade.depois.domain.AberturaRecusadaException;
import com.design.pattenrs.adrianorabello.facade.depois.domain.ContaAberta;
import com.design.pattenrs.adrianorabello.facade.depois.domain.SolicitacaoDeConta;
import com.design.pattenrs.adrianorabello.facade.depois.infra.BureauDeCredito;
import com.design.pattenrs.adrianorabello.facade.depois.infra.CoreBancario;
import com.design.pattenrs.adrianorabello.facade.depois.infra.DiretorioPix;
import com.design.pattenrs.adrianorabello.facade.depois.infra.EmissorDeCartao;
import com.design.pattenrs.adrianorabello.facade.depois.infra.NotificadorDeEmail;

import java.math.BigDecimal;

/**
 * Papel no padrão: Facade.
 * Um método simples (abrirConta) que esconde 5 subsistemas e a ORDEM em que precisam ser chamados.
 * Os subsistemas não sabem que a fachada existe.
 */
public class AberturaDeContaFacade {

    private final BureauDeCredito bureau;
    private final CoreBancario core;
    private final EmissorDeCartao emissor;
    private final NotificadorDeEmail notificador;
    private final DiretorioPix diretorioPix;

    public AberturaDeContaFacade(BureauDeCredito bureau, CoreBancario core, EmissorDeCartao emissor,
                                 NotificadorDeEmail notificador, DiretorioPix diretorioPix) {
        this.bureau = bureau;
        this.core = core;
        this.emissor = emissor;
        this.notificador = notificador;
        this.diretorioPix = diretorioPix;
    }

    /** Interface de alto nível: o cliente pede "abrir conta" e recebe o resultado pronto. */
    public ContaAberta abrirConta(SolicitacaoDeConta solicitacao) {
        // 1) Subsistema de crédito
        int score = bureau.consultarScore(solicitacao.cpf());
        if (score < 400) {
            throw new AberturaRecusadaException("Score insuficiente: " + score);
        }
        // 2) Subsistema core bancário
        String conta = core.criarConta(solicitacao.cpf(), solicitacao.nome());
        // 3) Subsistema de cartões (a regra de limite agora vive em UM lugar)
        BigDecimal limite = limitePorScore(score);
        String finalDoCartao = emissor.emitir(conta, limite);
        // 4) NOVA DEMANDA: registrar a chave PIX. Uma linha aqui, e os canais não mudam.
        diretorioPix.registrarChave(solicitacao.cpf(), conta);
        // 5) Subsistema de notificação
        notificador.enviar(solicitacao.email(), "Olá " + solicitacao.nome() + ", sua conta " + conta + " está pronta!");

        return new ContaAberta(conta, finalDoCartao, limite);
    }

    private BigDecimal limitePorScore(int score) {
        if (score >= 800) {
            return new BigDecimal("5000.00");
        }
        if (score >= 600) {
            return new BigDecimal("2000.00");
        }
        return new BigDecimal("500.00");
    }
}
