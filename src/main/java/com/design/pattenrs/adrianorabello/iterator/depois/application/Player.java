package com.design.pattenrs.adrianorabello.iterator.depois.application;

import com.design.pattenrs.adrianorabello.iterator.depois.domain.Musica;
import com.design.pattenrs.adrianorabello.iterator.depois.domain.Playlist;

import java.util.ArrayList;
import java.util.List;

/**
 * Papel no padrão: Client.
 * Não sabe como a playlist guarda as músicas nem como cada modo percorre: só itera.
 */
public class Player {

    public List<String> ordemSequencial(Playlist playlist) {
        return titulos(playlist); // Playlist é Iterable: o percurso padrão
    }

    public List<String> ordemAleatoria(Playlist playlist, long semente) {
        return titulos(playlist.aleatoria(semente));
    }

    public List<String> ordemNaoOuvidas(Playlist playlist) {
        return titulos(playlist.naoOuvidas());
    }

    public List<String> ordemRadio(Playlist playlist) {
        return titulos(playlist.intercalandoArtistas());
    }

    /** UM laço só serve para TODOS os modos, porque todos falam a mesma interface (Iterator). */
    private List<String> titulos(Iterable<Musica> percurso) {
        List<String> titulos = new ArrayList<>();
        for (Musica musica : percurso) {
            titulos.add(musica.titulo());
        }
        return titulos;
    }
}
