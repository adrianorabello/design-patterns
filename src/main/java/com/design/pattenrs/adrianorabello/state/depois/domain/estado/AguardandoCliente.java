package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/** Papel no padrão: ConcreteState. SLA pausado enquanto o cliente não responde. */
public class AguardandoCliente implements EstadoDoChamado {

    @Override
    public Status status() {
        return Status.AGUARDANDO_CLIENTE;
    }

    @Override
    public String sla() {
        return "pausado";
    }

    @Override
    public void responderCliente(Chamado chamado) {
        chamado.mudarPara(new EmAtendimento());
    }
}
