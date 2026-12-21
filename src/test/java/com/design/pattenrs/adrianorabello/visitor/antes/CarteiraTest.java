package com.design.pattenrs.adrianorabello.visitor.antes;

import com.design.pattenrs.adrianorabello.visitor.antes.domain.Acao;
import com.design.pattenrs.adrianorabello.visitor.antes.domain.Carteira;
import com.design.pattenrs.adrianorabello.visitor.antes.domain.Cdb;
import com.design.pattenrs.adrianorabello.visitor.antes.domain.FundoImobiliario;
import com.design.pattenrs.adrianorabello.visitor.antes.domain.Ativo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Visitor (antes): relatórios da carteira")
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
    @DisplayName("Tipo esquecido (a dor)")
    class TipoEsquecido {

        @Test
        @DisplayName("um tipo de ativo não previsto nas cadeias de instanceof só falha em runtime")
        void tipoNaoPrevisto() {
            Ativo tesouroDireto = new Ativo() { };
            carteira.adicionar(tesouroDireto);

            assertThatThrownBy(carteira::valorTotal).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
