package com.design.pattenrs.adrianorabello.command.depois.dispositivo;

/** Papel no padrão: Receiver. Ar-condicionado. */
public class ArCondicionado {

    private final String local;
    private boolean ligado;
    private int temperatura = 24;

    public ArCondicionado(String local) {
        this.local = local;
    }

    public void ligar() { ligado = true; }

    public void desligar() { ligado = false; }

    public void ajustarTemperatura(int temperatura) {
        if (temperatura < 16 || temperatura > 30) {
            throw new IllegalArgumentException("Temperatura deve estar entre 16 e 30");
        }
        this.temperatura = temperatura;
    }

    public String local() { return local; }
    public boolean ligado() { return ligado; }
    public int temperatura() { return temperatura; }
}
