package com.design.pattenrs.adrianorabello.iterator.depois;

import com.design.pattenrs.adrianorabello.iterator.depois.application.Player;
import com.design.pattenrs.adrianorabello.iterator.depois.domain.Musica;
import com.design.pattenrs.adrianorabello.iterator.depois.domain.Playlist;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Iterator (depois): modos de reprodução")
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
    @DisplayName("Nova demanda: modo Rádio")
    class NovaDemanda {

        @Test
        @DisplayName("intercala artistas em rodízio")
        void radio() {
            assertThat(player.ordemRadio(mpb))
                    .containsExactly("Garota de Ipanema", "Construção", "Asa Branca", "Águas de Março", "Cálice");
        }
    }

    @Nested
    @DisplayName("Benefícios do Iterator")
    class Beneficios {

        @Test
        @DisplayName("dois percursos simultâneos são independentes")
        void percursosIndependentes() {
            Iterator<Musica> primeiro = mpb.iterator();
            Iterator<Musica> segundo = mpb.iterator();

            primeiro.next();
            primeiro.next();

            assertThat(segundo.next().titulo()).isEqualTo("Garota de Ipanema");
            assertThat(primeiro.next().titulo()).isEqualTo("Construção");
        }

        @Test
        @DisplayName("a playlist funciona com for-each, e o iterador avisa o fim")
        void forEachEFim() {
            List<String> artistas = new ArrayList<>();
            for (Musica musica : mpb.naoOuvidas()) {
                artistas.add(musica.artista());
            }
            Iterator<Musica> acabou = new Playlist("Vazia").iterator();

            assertThat(artistas).containsExactly("Tom", "Chico", "Chico");
            assertThatThrownBy(acabou::next).isInstanceOf(NoSuchElementException.class);
        }
    }
}
