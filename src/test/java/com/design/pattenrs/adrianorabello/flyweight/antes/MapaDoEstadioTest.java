package com.design.pattenrs.adrianorabello.flyweight.antes;

import com.design.pattenrs.adrianorabello.flyweight.antes.domain.MapaDoEstadio;
import com.design.pattenrs.adrianorabello.flyweight.antes.infra.ArmazenamentoDeImagens;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Flyweight (antes): mapa de assentos")
class MapaDoEstadioTest {

    private ArmazenamentoDeImagens armazenamento;
    private MapaDoEstadio mapa;

    @BeforeEach
    void montarMapa() {
        armazenamento = new ArmazenamentoDeImagens();
        mapa = new MapaDoEstadio(armazenamento);
        mapa.adicionarFileira("Arquibancada Norte", new BigDecimal("80.00"), "azul", "A", 500);
        mapa.adicionarFileira("Arquibancada Norte", new BigDecimal("80.00"), "azul", "B", 500);
        mapa.adicionarFileira("Cadeira Superior", new BigDecimal("150.00"), "verde", "C", 300);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("reservar devolve o preço do setor")
        void reservar() {
            assertThat(mapa.reservar("C", 12)).isEqualByComparingTo("150.00");
            assertThat(mapa.reservar("A", 1)).isEqualByComparingTo("80.00");
        }

        @Test
        @DisplayName("desenho mostra cor, posição e situação")
        void desenhar() {
            mapa.reservar("C", 12);

            assertThat(mapa.desenhar("C")).hasSize(300)
                    .startsWith("[verde] C-1 livre")
                    .contains("[verde] C-12 ocupado");
        }

        @Test
        @DisplayName("mapa tem 1.300 assentos")
        void quantidade() {
            assertThat(mapa.quantidadeDeAssentos()).isEqualTo(1300);
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("assento já ocupado não pode ser reservado de novo")
        void jaOcupado() {
            mapa.reservar("C", 12);

            assertThatThrownBy(() -> mapa.reservar("C", 12)).isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("assento inexistente é rejeitado")
        void inexistente() {
            assertThatThrownBy(() -> mapa.reservar("C", 999)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Custo de memória (a dor)")
    class CustoDeMemoria {

        @Test
        @DisplayName("uma leitura de imagem por assento: 1.300 leituras e ~5,3 MB")
        void umaImagemPorAssento() {
            assertThat(armazenamento.leituras()).isEqualTo(1300);
            assertThat(mapa.bytesDeImagemEmMemoria()).isEqualTo(1300L * ArmazenamentoDeImagens.TAMANHO_DA_IMAGEM);
        }
    }
}
