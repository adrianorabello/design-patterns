package com.design.pattenrs.adrianorabello.mediator.depois.torre;

import com.design.pattenrs.adrianorabello.mediator.depois.domain.Aeronave;

/**
 * Papel no padrão: Mediator.
 * Única "pessoa" com quem as aeronaves conversam.
 */
public interface TorreDeControle {

    void solicitarPouso(Aeronave aeronave);

    void solicitarDecolagem(Aeronave aeronave);

    void pistaLiberada(Aeronave aeronave);
}
