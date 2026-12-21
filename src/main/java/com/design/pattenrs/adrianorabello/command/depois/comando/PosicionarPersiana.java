package com.design.pattenrs.adrianorabello.command.depois.comando;

import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Persiana;

/** Papel no padrão: ConcreteCommand. */
public class PosicionarPersiana implements Comando {

    private final Persiana persiana;
    private final int novaPosicao;
    private int posicaoAnterior;

    public PosicionarPersiana(Persiana persiana, int novaPosicao) {
        this.persiana = persiana;
        this.novaPosicao = novaPosicao;
    }

    @Override
    public void executar() {
        int anterior = persiana.posicao();
        persiana.posicionar(novaPosicao);
        posicaoAnterior = anterior;
    }

    @Override
    public void desfazer() {
        persiana.posicionar(posicaoAnterior);
    }
}
