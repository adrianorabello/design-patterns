package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/**
 * Papel no padrão: ConcreteState.
 * NOVA DEMANDA: nível 2. Todas as regras deste estado estão aqui, juntas.
 * Não sobrescreve solicitarInformacao: em ESCALADO isso não é permitido.
 */
public class Escalado implements EstadoDoChamado {

    @Override
    public Status status() {
        return Status.ESCALADO;
    }

    @Override
    public String sla() {
        return "8h com especialista";
    }

    @Override
    public void resolver(Chamado chamado, String solucao) {
        Resolvido.registrarSolucao(chamado, solucao);
    }
}
