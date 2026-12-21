package com.design.pattenrs.adrianorabello.iterator.antes.domain;

public record Musica(String titulo, String artista, int duracaoEmSegundos, boolean ouvida) {

    public Musica {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }
    }
}
