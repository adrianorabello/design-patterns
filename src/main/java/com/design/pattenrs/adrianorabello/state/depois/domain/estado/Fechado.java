package com.design.pattenrs.adrianorabello.state.depois.domain.estado;

import com.design.pattenrs.adrianorabello.state.depois.domain.Status;

/** Papel no padrão: ConcreteState. Estado final: não sobrescreve nenhuma ação, então todas são negadas. */
public class Fechado implements EstadoDoChamado {

    @Override
    public Status status() {
        return Status.FECHADO;
    }

    @Override
    public String sla() {
        return "encerrado";
    }
}
