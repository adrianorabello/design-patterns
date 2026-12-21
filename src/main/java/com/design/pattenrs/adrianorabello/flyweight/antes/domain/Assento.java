package com.design.pattenrs.adrianorabello.flyweight.antes.domain;

import java.math.BigDecimal;

/**
 * Versão "sem padrão": cada assento carrega TODOS os dados do setor,
 * inclusive a própria cópia da imagem da visão (idêntica à de milhares de vizinhos).
 */
public class Assento {

    private final String fila;
    private final int numero;
    private boolean ocupado;

    // DOR: estes 4 campos se repetem em todos os assentos do mesmo setor.
    private final String nomeDoSetor;
    private final BigDecimal preco;
    private final String cor;
    private final byte[] imagemDaVisao;

    public Assento(String fila, int numero, String nomeDoSetor, BigDecimal preco, String cor, byte[] imagemDaVisao) {
        this.fila = fila;
        this.numero = numero;
        this.nomeDoSetor = nomeDoSetor;
        this.preco = preco;
        this.cor = cor;
        this.imagemDaVisao = imagemDaVisao;
    }

    public void ocupar() {
        if (ocupado) {
            throw new IllegalStateException("Assento " + fila + "-" + numero + " já está ocupado");
        }
        ocupado = true;
    }

    public String desenhar() {
        return "[" + cor + "] " + fila + "-" + numero + (ocupado ? " ocupado" : " livre");
    }

    public String fila() { return fila; }
    public int numero() { return numero; }
    public BigDecimal preco() { return preco; }
    public String nomeDoSetor() { return nomeDoSetor; }
    public int tamanhoDaImagem() { return imagemDaVisao.length; }
}
