package com.design.pattenrs.adrianorabello.iterator.antes.application;

import com.design.pattenrs.adrianorabello.iterator.antes.domain.Musica;
import com.design.pattenrs.adrianorabello.iterator.antes.domain.Playlist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Versão "sem padrão": o player sabe que a playlist é um array
 * e implementa cada modo de percurso com índices.
 */
public class Player {

    public List<String> ordemSequencial(Playlist playlist) {
        List<String> titulos = new ArrayList<>();
        // DOR: acoplamento à estrutura interna (array + contador).
        for (int i = 0; i < playlist.getQuantidade(); i++) {
            titulos.add(playlist.getMusicas()[i].titulo());
        }
        return titulos;
    }

    public List<String> ordemAleatoria(Playlist playlist, long semente) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < playlist.getQuantidade(); i++) {
            indices.add(i);
        }
        Collections.shuffle(indices, new Random(semente));
        List<String> titulos = new ArrayList<>();
        for (int indice : indices) {
            titulos.add(playlist.getMusicas()[indice].titulo());
        }
        return titulos;
    }

    public List<String> ordemNaoOuvidas(Playlist playlist) {
        List<String> titulos = new ArrayList<>();
        // DOR: mesmo laço de novo, agora com um filtro no meio.
        for (int i = 0; i < playlist.getQuantidade(); i++) {
            Musica musica = playlist.getMusicas()[i];
            if (!musica.ouvida()) {
                titulos.add(musica.titulo());
            }
        }
        return titulos;
    }
}
