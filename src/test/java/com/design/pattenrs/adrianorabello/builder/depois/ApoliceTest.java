package com.design.pattenrs.adrianorabello.builder.depois;

import com.design.pattenrs.adrianorabello.builder.depois.application.PacotesDeSeguro;
import com.design.pattenrs.adrianorabello.builder.depois.domain.Apolice;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Builder (depois): cotação de apólice")
class ApoliceTest {

    private static final BigDecimal VALOR = new BigDecimal("80000");
    private final PacotesDeSeguro pacotes = new PacotesDeSeguro();

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("só obrigatórios: 2% do valor do veículo")
        void soObrigatorios() {
            assertThat(Apolice.builder("Ana", "ABC1D23", VALOR).build().premioAnual()).isEqualByComparingTo("1600.00");
        }

        @Test
        @DisplayName("pacote básico: terceiros 50 mil + assistência")
        void basico() {
            assertThat(pacotes.basico("Ana", "ABC1D23", VALOR).build().premioAnual()).isEqualByComparingTo("1970.00");
        }

        @Test
        @DisplayName("pacote completo sem bônus")
        void completo() {
            assertThat(pacotes.completo("Ana", "ABC1D23", VALOR).build().premioAnual()).isEqualByComparingTo("4325.00");
        }

        @Test
        @DisplayName("pacote completo com classe de bônus 3 (−9%)")
        void completoComBonus() {
            Apolice apolice = pacotes.completo("Ana", "ABC1D23", VALOR).comClasseDeBonus(3).build();

            assertThat(apolice.premioAnual()).isEqualByComparingTo("3935.75");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("carro reserva sem colisão nem roubo é rejeitado")
        void carroReservaSemCobertura() {
            assertThatThrownBy(() -> Apolice.builder("Ana", "ABC1D23", VALOR).comCarroReserva(5).build())
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("colisão ou roubo");
        }

        @Test
        @DisplayName("classe de bônus acima de 10 é rejeitada")
        void classeInvalida() {
            assertThatThrownBy(() -> Apolice.builder("Ana", "ABC1D23", VALOR).comColisao().comClasseDeBonus(11).build())
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("segurado em branco é rejeitado")
        void seguradoEmBranco() {
            assertThatThrownBy(() -> Apolice.builder(" ", "ABC1D23", VALOR).build())
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: cobertura de vidros")
    class NovaDemanda {

        @Test
        @DisplayName("vidros soma R$ 250 ao prêmio")
        void vidros() {
            Apolice apolice = Apolice.builder("Ana", "ABC1D23", VALOR).comVidros().build();

            assertThat(apolice.premioAnual()).isEqualByComparingTo("1850.00");
        }
    }

    @Nested
    @DisplayName("Benefícios do Builder")
    class Beneficios {

        @Test
        @DisplayName("a ordem das opções não importa: cada uma tem nome")
        void ordemNaoImporta() {
            Apolice a = Apolice.builder("Ana", "ABC1D23", VALOR).comRoubo().comAssistencia24h().build();
            Apolice b = Apolice.builder("Ana", "ABC1D23", VALOR).comAssistencia24h().comRoubo().build();

            assertThat(a.premioAnual()).isEqualByComparingTo(b.premioAnual()).isEqualByComparingTo("2520.00");
        }

        @Test
        @DisplayName("o Director entrega um Builder que ainda pode ser personalizado")
        void directorPersonalizavel() {
            Apolice apolice = pacotes.basico("Ana", "ABC1D23", VALOR).comVidros().build();

            assertThat(apolice.assistencia24h()).isTrue();
            assertThat(apolice.vidros()).isTrue();
            assertThat(apolice.premioAnual()).isEqualByComparingTo("2220.00");
        }
    }
}
