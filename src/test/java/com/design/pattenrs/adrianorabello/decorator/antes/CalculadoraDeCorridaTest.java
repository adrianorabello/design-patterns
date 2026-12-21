package com.design.pattenrs.adrianorabello.decorator.antes;

import com.design.pattenrs.adrianorabello.decorator.antes.application.CalculadoraDeCorrida;
import com.design.pattenrs.adrianorabello.decorator.antes.domain.Corrida;
import com.design.pattenrs.adrianorabello.decorator.antes.domain.Recibo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Decorator (antes): preço da corrida")
class CalculadoraDeCorridaTest {

    private final CalculadoraDeCorrida calculadora = new CalculadoraDeCorrida();
    private final Corrida corrida = new Corrida(new BigDecimal("10"), 20);

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("só tarifa base: R$ 30,00")
        void base() {
            assertThat(calculadora.calcular(corrida, false, null, null).valor()).isEqualByComparingTo("30.00");
        }

        @Test
        @DisplayName("pedágio + pet: R$ 44,40")
        void pedagioEPet() {
            assertThat(calculadora.calcular(corrida, true, new BigDecimal("6.40"), null).valor())
                    .isEqualByComparingTo("44.40");
        }

        @Test
        @DisplayName("pedágio + pet + dinâmica 1,5: R$ 66,60 com recibo completo")
        void tudo() {
            Recibo recibo = calculadora.calcular(corrida, true, new BigDecimal("6.40"), new BigDecimal("1.5"));

            assertThat(recibo.valor()).isEqualByComparingTo("66.60");
            assertThat(recibo.itens()).containsExactly(
                    "Corrida base: 30.00", "Pedágio: 6.40", "Pet: 8.00", "Dinâmica x1.5");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("fator dinâmico acima de 3,0 é rejeitado")
        void fatorInvalido() {
            assertThatThrownBy(() -> calculadora.calcular(corrida, false, null, new BigDecimal("3.5")))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("pedágio negativo é rejeitado")
        void pedagioNegativo() {
            assertThatThrownBy(() -> calculadora.calcular(corrida, false, new BigDecimal("-1"), null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("distância zero é rejeitada")
        void distanciaZero() {
            assertThatThrownBy(() -> new Corrida(BigDecimal.ZERO, 10)).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
