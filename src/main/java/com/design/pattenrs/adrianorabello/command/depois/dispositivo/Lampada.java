package com.design.pattenrs.adrianorabello.command.depois.dispositivo;

/** Papel no padrão: Receiver. Lâmpada inteligente. */
public class Lampada {

    private final String local;
    private boolean ligada;
    private int brilho = 100;

    public Lampada(String local) {
        this.local = local;
    }

    public void ligar() { ligada = true; }

    public void desligar() { ligada = false; }

    public void ajustarBrilho(int brilho) {
        if (brilho < 0 || brilho > 100) {
            throw new IllegalArgumentException("Brilho deve estar entre 0 e 100");
        }
        this.brilho = brilho;
    }

    public String local() { return local; }
    public boolean ligada() { return ligada; }
    public int brilho() { return brilho; }
}
