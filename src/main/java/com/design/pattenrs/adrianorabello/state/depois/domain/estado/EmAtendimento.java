package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/** Papel no padrão: ConcreteState. */
public class EmAtendimento implements EstadoDoChamado {

    @Override
    public Status status() {
        return Status.EM_ATENDIMENTO;
    }

    @Override
    public String sla() {
        return "24h para solução";
    }

    @Override
    public void solicitarInformacao(Chamado chamado) {
        chamado.mudarPara(new AguardandoCliente());
    }

    @Override
    public void resolver(Chamado chamado, String solucao) {
        Resolvido.registrarSolucao(chamado, solucao);
    }

    /** NOVA DEMANDA: transição de entrada para o novo estado. */
    @Override
    public void escalar(Chamado chamado) {
        chamado.mudarPara(new Escalado());
    }
}
