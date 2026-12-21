package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/** Papel no padrão: ConcreteState. Em ABERTO, a única ação possível é atender. */
public class Aberto implements EstadoDoChamado {

    @Override
    public Status status() {
        return Status.ABERTO;
    }

    @Override
    public String sla() {
        return "4h para primeiro atendimento";
    }

    @Override
    public void atender(Chamado chamado, String agente) {
        if (agente == null || agente.isBlank()) {
            throw new IllegalArgumentException("Agente é obrigatório");
        }
        chamado.definirAgente(agente);
        chamado.mudarPara(new EmAtendimento()); // o próprio estado decide a transição
    }
}
