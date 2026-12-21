package com.design.pattenrs.adrianorabello.iterator.antes.domain;

/**
 * Versão "sem padrão": guarda as músicas num array de capacidade fixa
 * e ENTREGA esse array para quem quiser percorrer.
 */
public class Playlist {

    public static final int CAPACIDADE = 100;

    private final String nome;
    private final Musica[] musicas = new Musica[CAPACIDADE];
    private int quantidade;

    public Playlist(String nome) {
        this.nome = nome;
    }

    public void adicionar(Musica musica) {
        if (quantidade == CAPACIDADE) {
            throw new IllegalStateException("Playlist cheia (máximo " + CAPACIDADE + ")");
        }
        musicas[quantidade++] = musica;
    }

    // DOR: expõe a representação interna. As posições depois de "quantidade" são null,
    // e todo cliente precisa saber disso.
    public Musica[] getMusicas() {
        return musicas;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public String nome() {
        return nome;
    }
}
