package com.design.pattenrs.adrianorabello.memento.antes.application;

import com.design.pattenrs.adrianorabello.memento.antes.domain.Cor;
import com.design.pattenrs.adrianorabello.memento.antes.domain.Motor;
import com.design.pattenrs.adrianorabello.memento.antes.domain.Opcional;

import java.util.Set;

/** DOR: espelho dos campos da configuração. Campo novo lá = campo novo aqui. */
public record CopiaDaConfiguracao(Cor cor, Motor motor, Set<Opcional> opcionais) {
}
