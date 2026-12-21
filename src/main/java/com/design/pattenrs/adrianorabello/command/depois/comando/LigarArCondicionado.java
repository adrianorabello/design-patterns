package com.design.pattenrs.adrianorabello.command.depois.comando;

import com.design.pattenrs.adrianorabello.command.depois.dispositivo.ArCondicionado;

/** Papel no padrão: ConcreteCommand. */
public class LigarArCondicionado implements Comando {

    private final ArCondicionado ar;
    private boolean estavaLigado;

    public LigarArCondicionado(ArCondicionado ar) {
        this.ar = ar;
    }

    @Override
    public void executar() {
        estavaLigado = ar.ligado();
        ar.ligar();
    }

    @Override
    public void desfazer() {
        if (!estavaLigado) {
            ar.desligar();
        }
    }
}
