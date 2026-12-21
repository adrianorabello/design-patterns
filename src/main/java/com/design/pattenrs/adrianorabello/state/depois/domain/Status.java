package com.design.pattenrs.adrianorabello.state.depois.domain;

/** Rótulo do estado, para exibição e histórico. O COMPORTAMENTO mora nas classes de estado. */
public enum Status {
    ABERTO,
    EM_ATENDIMENTO,
    AGUARDANDO_CLIENTE,
    ESCALADO,
    RESOLVIDO,
    FECHADO
}
