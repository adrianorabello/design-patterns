package com.design.pattenrs.adrianorabello.builder.antes;

import com.design.pattenrs.adrianorabello.builder.antes.application.ServicoDeCotacao;
import com.design.pattenrs.adrianorabello.builder.antes.domain.Apolice;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Builder (antes): cotação de apólice")
class ApoliceTest {

    private static final BigDecimal VALOR = new BigDecimal("80000");
    private final ServicoDeCotacao cotacao = new ServicoDeCotacao();

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("só obrigatórios: 2% do valor do veículo")
        void soObrigatorios() {
            assertThat(new Apolice("Ana", "ABC1D23", VALOR).premioAnual()).isEqualByComparingTo("1600.00");
        }

        @Test
        @DisplayName("pacote básico: terceiros 50 mil + assistência")
        void basico() {
            assertThat(cotacao.cotarBasico("Ana", "ABC1D23", VALOR).premioAnual()).isEqualByComparingTo("1970.00");
        }

        @Test
        @DisplayName("pacote completo sem bônus")
        void completo() {
            assertThat(cotacao.cotarCompleto("Ana", "ABC1D23", VALOR, 0).premioAnual()).isEqualByComparingTo("4325.00");
        }

        @Test
        @DisplayName("pacote completo com classe de bônus 3 (−9%)")
        void completoComBonus() {
            assertThat(cotacao.cotarCompleto("Ana", "ABC1D23", VALOR, 3).premioAnual()).isEqualByComparingTo("3935.75");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("carro reserva sem colisão nem roubo é rejeitado")
        void carroReservaSemCobertura() {
            assertThatThrownBy(() -> new Apolice("Ana", "ABC1D23", VALOR, false, false, null, 5, false, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("colisão ou roubo");
        }

        @Test
        @DisplayName("classe de bônus acima de 10 é rejeitada")
        void classeInvalida() {
            assertThatThrownBy(() -> new Apolice("Ana", "ABC1D23", VALOR, true, false, null, 0, false, 11))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("segurado em branco é rejeitado")
        void seguradoEmBranco() {
            assertThatThrownBy(() -> new Apolice(" ", "ABC1D23", VALOR))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
