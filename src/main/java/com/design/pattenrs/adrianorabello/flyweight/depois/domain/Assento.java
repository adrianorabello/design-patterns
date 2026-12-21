package com.design.pattenrs.adrianorabello.flyweight.depois.domain;

/**
 * Papel no padrão: Context.
 * Guarda só o estado EXTRÍNSECO (único de cada assento) e uma referência ao flyweight compartilhado.
 */
public class Assento {

    private final String fila;
    private final int numero;
    private boolean ocupado;
    private final Setor setor; // compartilhado: milhares de assentos apontam para o MESMO objeto

    public Assento(String fila, int numero, Setor setor) {
        this.fila = fila;
        this.numero = numero;
        this.setor = setor;
    }

    public void ocupar() {
        if (ocupado) {
            throw new IllegalStateException("Assento " + fila + "-" + numero + " já está ocupado");
        }
        ocupado = true;
    }

    public String desenhar() {
        // Passa o estado extrínseco para o flyweight trabalhar.
        return setor.desenhar(fila, numero, ocupado);
    }

    public String fila() { return fila; }
    public int numero() { return numero; }
    public Setor setor() { return setor; }
}
