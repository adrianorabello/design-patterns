package com.design.pattenrs.adrianorabello.command.depois.comando;

import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Lampada;

/** Papel no padrão: ConcreteCommand. */
public class AjustarBrilho implements Comando {

    private final Lampada lampada;
    private final int novoBrilho;
    private int brilhoAnterior;

    public AjustarBrilho(Lampada lampada, int novoBrilho) {
        this.lampada = lampada;
        this.novoBrilho = novoBrilho;
    }

    @Override
    public void executar() {
        int anterior = lampada.brilho();
        lampada.ajustarBrilho(novoBrilho); // se lançar exceção, o estado anterior não é sobrescrito
        brilhoAnterior = anterior;
    }

    @Override
    public void desfazer() {
        lampada.ajustarBrilho(brilhoAnterior);
    }
}
