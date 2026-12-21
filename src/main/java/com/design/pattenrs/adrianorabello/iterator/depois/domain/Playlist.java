package com.design.pattenrs.adrianorabello.iterator.depois.domain;

import com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao.IteradorAleatorio;
import com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao.IteradorIntercalandoArtistas;
import com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao.IteradorNaoOuvidas;
import com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao.IteradorSequencial;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Papel no padrão: ConcreteAggregate.
 * A estrutura interna é PRIVADA. Para percorrer, o cliente pede um iterador.
 */
public class Playlist implements Iterable<Musica> {

    public static final int CAPACIDADE = 100;

    private final String nome;
    private final List<Musica> musicas = new ArrayList<>(); // pode mudar sem afetar nenhum cliente

    public Playlist(String nome) {
        this.nome = nome;
    }

    public void adicionar(Musica musica) {
        if (musicas.size() == CAPACIDADE) {
            throw new IllegalStateException("Playlist cheia (máximo " + CAPACIDADE + ")");
        }
        musicas.add(musica);
    }

    /** Percurso padrão (sequencial): é o que o for-each usa. */
    @Override
    public Iterator<Musica> iterator() {
        return new IteradorSequencial(List.copyOf(musicas));
    }

    // Métodos-fábrica de iteradores: cada modo de reprodução é um percurso diferente da mesma coleção.

    public Iterable<Musica> aleatoria(long semente) {
        return () -> new IteradorAleatorio(List.copyOf(musicas), semente);
    }

    public Iterable<Musica> naoOuvidas() {
        return () -> new IteradorNaoOuvidas(List.copyOf(musicas));
    }

    /** NOVA DEMANDA: modo Rádio. Só um novo iterador; Player e os outros modos não mudaram. */
    public Iterable<Musica> intercalandoArtistas() {
        return () -> new IteradorIntercalandoArtistas(List.copyOf(musicas));
    }

    public String nome() {
        return nome;
    }
}
