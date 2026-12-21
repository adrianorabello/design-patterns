package com.design.pattenrs.adrianorabello.command.depois.dispositivo;

/** Papel no padrão: Receiver. Persiana motorizada: 0 = fechada, 100 = aberta. */
public class Persiana {

    private final String local;
    private int posicao = 100;

    public Persiana(String local) {
        this.local = local;
    }

    public void posicionar(int posicao) {
        if (posicao < 0 || posicao > 100) {
            throw new IllegalArgumentException("Posição deve estar entre 0 e 100");
        }
        this.posicao = posicao;
    }

    public String local() { return local; }
    public int posicao() { return posicao; }
}
