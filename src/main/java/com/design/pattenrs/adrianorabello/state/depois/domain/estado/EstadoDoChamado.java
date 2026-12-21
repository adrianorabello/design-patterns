package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/**
 * Papel no padrão: State.
 * Declara TODAS as ações. A implementação padrão é "não permitido",
 * então cada ConcreteState só sobrescreve o que ele realmente aceita.
 */
public interface EstadoDoChamado {

    Status status();

    String sla();

    default void atender(Chamado chamado, String agente) { throw naoPermitido("atender"); }

    default void solicitarInformacao(Chamado chamado) { throw naoPermitido("solicitar informação em"); }

    default void responderCliente(Chamado chamado) { throw naoPermitido("registrar resposta em"); }

    default void resolver(Chamado chamado, String solucao) { throw naoPermitido("resolver"); }

    default void reabrir(Chamado chamado) { throw naoPermitido("reabrir"); }

    default void fechar(Chamado chamado) { throw naoPermitido("fechar"); }

    /** NOVA DEMANDA: escalar para o nível 2 (só EmAtendimento aceita). */
    default void escalar(Chamado chamado) { throw naoPermitido("escalar"); }

    private IllegalStateException naoPermitido(String acao) {
        return new IllegalStateException("Não é possível " + acao + " um chamado " + status());
    }
}
