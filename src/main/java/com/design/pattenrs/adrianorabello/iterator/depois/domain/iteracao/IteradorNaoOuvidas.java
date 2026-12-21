package com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao;

import com.design.pattenrs.adrianorabello.iterator.depois.domain.Musica;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** Papel no padrão: ConcreteIterator. Percurso filtrado: pula as músicas já ouvidas. */
public class IteradorNaoOuvidas implements Iterator<Musica> {

    private final List<Musica> musicas;
    private int posicao;

    public IteradorNaoOuvidas(List<Musica> musicas) {
        this.musicas = musicas;
        avancarAteNaoOuvida();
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
        Musica atual = musicas.get(posicao++);
        avancarAteNaoOuvida();
        return atual;
    }

    private void avancarAteNaoOuvida() {
        while (posicao < musicas.size() && musicas.get(posicao).ouvida()) {
            posicao++;
        }
    }
}
