package com.design.pattenrs.adrianorabello.iterator.antes;

import com.design.pattenrs.adrianorabello.iterator.antes.application.Player;
import com.design.pattenrs.adrianorabello.iterator.antes.domain.Musica;
import com.design.pattenrs.adrianorabello.iterator.antes.domain.Playlist;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Iterator (antes): modos de reprodução")
class PlayerTest {

    private final Player player = new Player();
    private Playlist mpb;

    @BeforeEach
    void montarPlaylist() {
        mpb = new Playlist("Clássicos da MPB");
        mpb.adicionar(new Musica("Garota de Ipanema", "Tom", 300, true));
        mpb.adicionar(new Musica("Águas de Março", "Tom", 210, false));
        mpb.adicionar(new Musica("Construção", "Chico", 384, false));
        mpb.adicionar(new Musica("Asa Branca", "Gonzaga", 180, true));
        mpb.adicionar(new Musica("Cálice", "Chico", 240, false));
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("sequencial: ordem de inclusão")
        void sequencial() {
            assertThat(player.ordemSequencial(mpb))
                    .containsExactly("Garota de Ipanema", "Águas de Março", "Construção", "Asa Branca", "Cálice");
        }

        @Test
        @DisplayName("só não ouvidas")
        void naoOuvidas() {
            assertThat(player.ordemNaoOuvidas(mpb)).containsExactly("Águas de Março", "Construção", "Cálice");
        }

        @Test
        @DisplayName("aleatório: todas as músicas, reproduzível pela semente")
        void aleatorio() {
            assertThat(player.ordemAleatoria(mpb, 42))
                    .containsExactlyInAnyOrderElementsOf(player.ordemSequencial(mpb))
                    .isEqualTo(player.ordemAleatoria(mpb, 42));
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("a 101ª música é rejeitada")
        void playlistCheia() {
            Playlist cheia = new Playlist("Cheia");
            for (int i = 1; i <= Playlist.CAPACIDADE; i++) {
                cheia.adicionar(new Musica("Faixa " + i, "Banda", 100, false));
            }

            assertThatThrownBy(() -> cheia.adicionar(new Musica("Faixa 101", "Banda", 100, false)))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("música sem título é rejeitada")
        void semTitulo() {
            assertThatThrownBy(() -> new Musica(" ", "Tom", 100, false)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Estrutura exposta (a dor)")
    class EstruturaExposta {

        @Test
        @DisplayName("o array interno vaza para o cliente, com posições vazias no fim")
        void arrayExposto() {
            assertThat(mpb.getMusicas()).hasSize(Playlist.CAPACIDADE);
            assertThat(mpb.getMusicas()[5]).isNull();
        }
    }
}
