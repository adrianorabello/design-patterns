package com.design.pattenrs.adrianorabello.command.depois.comando;

import com.design.pattenrs.adrianorabello.command.depois.dispositivo.ArCondicionado;

/** Papel no padrão: ConcreteCommand. */
public class AjustarTemperatura implements Comando {

    private final ArCondicionado ar;
    private final int novaTemperatura;
    private int temperaturaAnterior;

    public AjustarTemperatura(ArCondicionado ar, int novaTemperatura) {
        this.ar = ar;
        this.novaTemperatura = novaTemperatura;
    }

    @Override
    public void executar() {
        int anterior = ar.temperatura();
        ar.ajustarTemperatura(novaTemperatura);
        temperaturaAnterior = anterior;
    }

    @Override
    public void desfazer() {
        ar.ajustarTemperatura(temperaturaAnterior);
    }
}
