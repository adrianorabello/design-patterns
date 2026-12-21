package com.design.pattenrs.adrianorabello.flyweight.depois;

import com.design.pattenrs.adrianorabello.flyweight.depois.domain.MapaDoEstadio;
import com.design.pattenrs.adrianorabello.flyweight.depois.infra.ArmazenamentoDeImagens;
import com.design.pattenrs.adrianorabello.flyweight.depois.domain.FabricaDeSetores;
import com.design.pattenrs.adrianorabello.flyweight.depois.domain.Setor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Flyweight (depois): mapa de assentos")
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
    @DisplayName("Nova demanda: final com 80 mil assentos e camarote")
    class NovaDemanda {

        @Test
        @DisplayName("80 mil assentos em 4 setores fazem só 4 leituras de imagem")
        void oitentaMil() {
            ArmazenamentoDeImagens armazenamentoDaFinal = new ArmazenamentoDeImagens();
            MapaDoEstadio final_ = new MapaDoEstadio(armazenamentoDaFinal);
            String[] setores = {"Arquibancada Norte", "Arquibancada Sul", "Cadeira Superior", "Camarote"};
            for (int i = 0; i < 80; i++) {
                String setor = setores[i % setores.length];
                final_.adicionarFileira(setor, new BigDecimal("80.00"), "cor-" + setor, "F" + i, 1000);
            }

            assertThat(final_.quantidadeDeAssentos()).isEqualTo(80_000);
            assertThat(armazenamentoDaFinal.leituras()).isEqualTo(4);
            assertThat(final_.bytesDeImagemEmMemoria()).isEqualTo(4L * ArmazenamentoDeImagens.TAMANHO_DA_IMAGEM);
        }
    }

    @Nested
    @DisplayName("Benefícios do Flyweight")
    class Beneficios {

        @Test
        @DisplayName("uma leitura de imagem por SETOR: 2 leituras e 8 KB")
        void umaImagemPorSetor() {
            assertThat(armazenamento.leituras()).isEqualTo(2);
            assertThat(mapa.bytesDeImagemEmMemoria()).isEqualTo(2L * ArmazenamentoDeImagens.TAMANHO_DA_IMAGEM);
        }

        @Test
        @DisplayName("a fábrica devolve a MESMA instância para o mesmo setor")
        void mesmaInstancia() {
            FabricaDeSetores fabrica = new FabricaDeSetores(new ArmazenamentoDeImagens());

            Setor primeiro = fabrica.obter("Camarote", new BigDecimal("450.00"), "dourado");
            Setor segundo = fabrica.obter("Camarote", new BigDecimal("450.00"), "dourado");

            assertThat(segundo).isSameAs(primeiro);
            assertThat(primeiro.desenhar("Z", 7, false)).isEqualTo("[dourado] Z-7 livre");
        }
    }
}
