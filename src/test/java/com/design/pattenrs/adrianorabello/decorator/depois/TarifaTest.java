package com.design.pattenrs.adrianorabello.decorator.depois;

import com.design.pattenrs.adrianorabello.decorator.depois.domain.Corrida;
import com.design.pattenrs.adrianorabello.decorator.depois.domain.Recibo;
import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.Tarifa;
import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.TarifaBase;
import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional.AdicionalNoturno;
import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional.AdicionalPedagio;
import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional.AdicionalPet;
import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional.TarifaDinamica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Decorator (depois): preço da corrida")
class TarifaTest {

    private final Corrida corrida = new Corrida(new BigDecimal("10"), 20);

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("só tarifa base: R$ 30,00")
        void base() {
            assertThat(new TarifaBase(corrida).recibo().valor()).isEqualByComparingTo("30.00");
        }

        @Test
        @DisplayName("pedágio + pet: R$ 44,40")
        void pedagioEPet() {
            Tarifa tarifa = new AdicionalPet(new AdicionalPedagio(new TarifaBase(corrida), new BigDecimal("6.40")));

            assertThat(tarifa.recibo().valor()).isEqualByComparingTo("44.40");
        }

        @Test
        @DisplayName("pedágio + pet + dinâmica 1,5: R$ 66,60 com recibo completo")
        void tudo() {
            Tarifa tarifa = new TarifaDinamica(
                    new AdicionalPet(
                            new AdicionalPedagio(new TarifaBase(corrida), new BigDecimal("6.40"))),
                    new BigDecimal("1.5"));

            Recibo recibo = tarifa.recibo();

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
            assertThatThrownBy(() -> new TarifaDinamica(new TarifaBase(corrida), new BigDecimal("3.5")))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("pedágio negativo é rejeitado")
        void pedagioNegativo() {
            assertThatThrownBy(() -> new AdicionalPedagio(new TarifaBase(corrida), new BigDecimal("-1")))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("distância zero é rejeitada")
        void distanciaZero() {
            assertThatThrownBy(() -> new Corrida(BigDecimal.ZERO, 10)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: adicional noturno")
    class NovaDemanda {

        @Test
        @DisplayName("noturno (+20%) empilhado sobre pet: (30 + 8) × 1,2 = R$ 45,60")
        void noturno() {
            Tarifa tarifa = new AdicionalNoturno(new AdicionalPet(new TarifaBase(corrida)));

            assertThat(tarifa.recibo().valor()).isEqualByComparingTo("45.60");
            assertThat(tarifa.itensDoRecibo()).containsExactly("Corrida base: 30.00", "Pet: 8.00", "Noturno +20%");
        }
    }

    @Nested
    @DisplayName("Benefícios do Decorator")
    class Beneficios {

        @Test
        @DisplayName("cada decorador é testável sozinho, sobre uma tarifa fake")
        void decoradorIsolado() {
            Tarifa fake = new Tarifa() {
                public BigDecimal valor() { return new BigDecimal("100"); }
                public List<String> itensDoRecibo() { return List.of("fake"); }
            };

            assertThat(new AdicionalPet(fake).valor()).isEqualByComparingTo("108");
            assertThat(new TarifaDinamica(fake, new BigDecimal("2")).valor()).isEqualByComparingTo("200");
        }

        @Test
        @DisplayName("a ordem da pilha é escolhida em runtime e muda o resultado")
        void ordemImporta() {
            Tarifa petDepoisDaDinamica = new AdicionalPet(new TarifaDinamica(new TarifaBase(corrida), new BigDecimal("2")));
            Tarifa petAntesDaDinamica = new TarifaDinamica(new AdicionalPet(new TarifaBase(corrida)), new BigDecimal("2"));

            assertThat(petDepoisDaDinamica.valor()).isEqualByComparingTo("68.00");
            assertThat(petAntesDaDinamica.valor()).isEqualByComparingTo("76.00");
        }
    }
}
