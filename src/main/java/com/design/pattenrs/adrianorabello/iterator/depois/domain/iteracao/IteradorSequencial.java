package com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao;

import com.design.pattenrs.adrianorabello.iterator.depois.domain.Musica;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** Papel no padrão: ConcreteIterator. Guarda a PRÓPRIA posição, independente de outros percursos. */
public class IteradorSequencial implements Iterator<Musica> {

    private final List<Musica> musicas;
    private int posicao;

    public IteradorSequencial(List<Musica> musicas) {
        this.musicas = musicas;
    }

    @Override
    public boolean hasNext() {
        return posicao < musicas.size();
    }

    @Override
    public Musica next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Fim da playlist");
        }
        return musicas.get(posicao++);
    }
}
