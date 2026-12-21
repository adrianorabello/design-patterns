package com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao;

import com.design.pattenrs.adrianorabello.iterator.depois.domain.Musica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

/** Papel no padrão: ConcreteIterator. Embaralha os índices uma vez (reproduzível pela semente). */
public class IteradorAleatorio implements Iterator<Musica> {

    private final List<Musica> musicas;
    private final List<Integer> ordem = new ArrayList<>();
    private int posicao;

    public IteradorAleatorio(List<Musica> musicas, long semente) {
        this.musicas = musicas;
        for (int i = 0; i < musicas.size(); i++) {
            ordem.add(i);
        }
        Collections.shuffle(ordem, new Random(semente));
    }

    @Override
    public boolean hasNext() {
        return posicao < ordem.size();
    }

    @Override
    public Musica next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Fim da playlist");
        }
        return musicas.get(ordem.get(posicao++));
    }
}
