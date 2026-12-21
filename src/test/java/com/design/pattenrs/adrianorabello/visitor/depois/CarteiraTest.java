package com.design.pattenrs.adrianorabello.visitor.depois;

import com.design.pattenrs.adrianorabello.visitor.depois.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Carteira;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.depois.domain.FundoImobiliario;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.CalculoDeValorDeMercado;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.Risco;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Visitor (depois): relatórios da carteira")
class CarteiraTest {

    private final Acao petr4 = new Acao("PETR4", 100, new BigDecimal("38.50"), new BigDecimal("0.08"));
    private final Cdb cdb = new Cdb("Banco Azul", new BigDecimal("10000.00"), new BigDecimal("0.12"));
    private final FundoImobiliario hglg11 = new FundoImobiliario("HGLG11", 50, new BigDecimal("160.00"), new BigDecimal("1.10"));

    private final Carteira carteira = new Carteira().adicionar(petr4).adicionar(cdb).adicionar(hglg11);

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("valor total de mercado: R$ 21.850,00")
        void valorTotal() {
            assertThat(carteira.valorTotal()).isEqualByComparingTo("21850.00");
        }

        @Test
        @DisplayName("rendimento anual estimado: R$ 2.168,00")
        void rendimento() {
            assertThat(carteira.rendimentoAnualEstimado()).isEqualByComparingTo("2168.00");
        }

        @Test
        @DisplayName("extrato com uma linha por ativo")
        void extrato() {
            assertThat(carteira.extrato()).containsExactly(
                    "Ação PETR4: 100 x R$ 38.50 = R$ 3850.00",
                    "CDB Banco Azul: aplicado R$ 10000.00 a 12% a.a.",
                    "FII HGLG11: 50 cotas x R$ 160.00 = R$ 8000.00");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("ação com quantidade zero é inválida")
        void quantidadeZero() {
            assertThatThrownBy(() -> new Acao("VALE3", 0, BigDecimal.TEN, BigDecimal.ZERO))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("CDB com valor aplicado negativo é inválido")
        void cdbNegativo() {
            assertThatThrownBy(() -> new Cdb("Banco X", new BigDecimal("-1"), BigDecimal.ONE))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: exposição por risco")
    class NovaDemanda {

        @Test
        @DisplayName("ALTO 3.850, MÉDIO 8.000, BAIXO 10.000")
        void exposicao() {
            assertThat(carteira.exposicaoPorRisco())
                    .containsEntry(Risco.ALTO, new BigDecimal("3850.00"))
                    .containsEntry(Risco.MEDIO, new BigDecimal("8000.00"))
                    .containsEntry(Risco.BAIXO, new BigDecimal("10000.00"));
        }
    }

    @Nested
    @DisplayName("Benefícios do Visitor")
    class Beneficios {

        @Test
        @DisplayName("um visitante pode ser aplicado a um único ativo")
        void visitanteIsolado() {
            assertThat(hglg11.aceitar(new CalculoDeValorDeMercado())).isEqualByComparingTo("8000.00");
        }

        @Test
        @DisplayName("qualquer análise nova entra pela carteira sem alterar ativos (ex.: contar tipos)")
        void analiseAdHoc() {
            VisitanteDeAtivo<String> tipo = new VisitanteDeAtivo<>() {
                public String visitar(Acao a) { return "renda variável"; }
                public String visitar(Cdb c) { return "renda fixa"; }
                public String visitar(FundoImobiliario f) { return "renda variável"; }
            };

            assertThat(carteira.aplicar(tipo)).containsExactly("renda variável", "renda fixa", "renda variável");
        }
    }
}
