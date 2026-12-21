package com.design.pattenrs.adrianorabello.iterator.depois.domain.iteracao;

import com.design.pattenrs.adrianorabello.iterator.depois.domain.Musica;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Papel no padrão: ConcreteIterator.
 * NOVA DEMANDA (modo Rádio): rodízio entre artistas, na ordem em que aparecem.
 * Toda a complexidade do percurso fica aqui; o cliente só chama hasNext()/next().
 */
public class IteradorIntercalandoArtistas implements Iterator<Musica> {

    // Uma fila de músicas por artista, preservando a ordem de primeira aparição.
    private final Deque<Deque<Musica>> filasPorArtista = new ArrayDeque<>();

    public IteradorIntercalandoArtistas(List<Musica> musicas) {
        Map<String, Deque<Musica>> porArtista = new LinkedHashMap<>();
        for (Musica musica : musicas) {
            porArtista.computeIfAbsent(musica.artista(), a -> new ArrayDeque<>()).add(musica);
        }
        filasPorArtista.addAll(porArtista.values());
    }

    @Override
    public boolean hasNext() {
        return !filasPorArtista.isEmpty();
    }

    @Override
    public Musica next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Fim da playlist");
        }
        Deque<Musica> filaDaVez = filasPorArtista.poll();   // artista da vez
        Musica musica = filaDaVez.poll();
        if (!filaDaVez.isEmpty()) {
            filasPorArtista.add(filaDaVez);                  // volta para o fim do rodízio
        }
        return musica;
    }
}
