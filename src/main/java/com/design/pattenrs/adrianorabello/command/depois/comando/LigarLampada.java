package com.design.pattenrs.adrianorabello.command.depois.comando;

import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Lampada;

/** Papel no padrão: ConcreteCommand. Liga o Receiver (Lampada); desfazer volta ao estado anterior. */
public class LigarLampada implements Comando {

    private final Lampada lampada;
    private boolean estavaLigada;

    public LigarLampada(Lampada lampada) {
        this.lampada = lampada;
    }

    @Override
    public void executar() {
        estavaLigada = lampada.ligada(); // guarda o necessário para desfazer
        lampada.ligar();                 // delega o trabalho ao Receiver
    }

    @Override
    public void desfazer() {
        if (!estavaLigada) {
            lampada.desligar();
        }
    }
}
