package com.design.pattenrs.adrianorabello.mediator.depois.domain;

import com.design.pattenrs.adrianorabello.mediator.depois.torre.TorreDeControle;

import static com.design.pattenrs.adrianorabello.mediator.depois.domain.EstadoDaAeronave.*;

/**
 * Papel no padrão: Colleague.
 * Conhece SÓ a torre. Não sabe quantas aeronaves existem nem quantas pistas há.
 */
public class Aeronave {

    private final String prefixo;
    private final TorreDeControle torre;
    private EstadoDaAeronave estado;

    public Aeronave(String prefixo, EstadoDaAeronave estadoInicial, TorreDeControle torre) {
        this.prefixo = prefixo;
        this.estado = estadoInicial;
        this.torre = torre;
    }

    // ---- O que a aeronave PEDE (sempre à torre, nunca a outra aeronave) ----

    public void solicitarPouso() {
        exigirEstado(EM_VOO);
        torre.solicitarPouso(this);
    }

    public void solicitarDecolagem() {
        exigirEstado(EM_SOLO);
        torre.solicitarDecolagem(this);
    }

    public void liberarPista() {
        exigirEstado(POUSANDO, DECOLANDO);
        estado = (estado == POUSANDO) ? EM_SOLO : PARTIU;
        torre.pistaLiberada(this); // avisa o mediador; quem vem depois é problema dele
    }

    // ---- O que a TORRE manda a aeronave fazer ----

    public void autorizarPouso() { estado = POUSANDO; }

    public void autorizarDecolagem() { estado = DECOLANDO; }

    public void aguardarPouso() { estado = AGUARDANDO_POUSO; }

    public void aguardarDecolagem() { estado = AGUARDANDO_DECOLAGEM; }

    private void exigirEstado(EstadoDaAeronave... permitidos) {
        for (EstadoDaAeronave permitido : permitidos) {
            if (estado == permitido) {
                return;
            }
        }
        throw new IllegalStateException(prefixo + " não pode fazer isso no estado " + estado);
    }

    public String prefixo() { return prefixo; }
    public EstadoDaAeronave estado() { return estado; }
}
