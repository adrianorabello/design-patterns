package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/** Papel no padrão: ConcreteState. */
public class Resolvido implements EstadoDoChamado {

    /** Regra de "entrada" em RESOLVIDO, compartilhada por quem pode resolver (EmAtendimento e Escalado). */
    static void registrarSolucao(Chamado chamado, String solucao) {
        if (solucao == null || solucao.isBlank()) {
            throw new IllegalArgumentException("Solução é obrigatória");
        }
        chamado.definirSolucao(solucao);
        chamado.mudarPara(new Resolvido());
    }

    @Override
    public Status status() {
        return Status.RESOLVIDO;
    }

    @Override
    public String sla() {
        return "fecha automaticamente em 72h";
    }

    @Override
    public void reabrir(Chamado chamado) {
        chamado.definirSolucao(null); // o agente responsável é mantido
        chamado.mudarPara(new EmAtendimento());
    }

    @Override
    public void fechar(Chamado chamado) {
        chamado.mudarPara(new Fechado());
    }
}
