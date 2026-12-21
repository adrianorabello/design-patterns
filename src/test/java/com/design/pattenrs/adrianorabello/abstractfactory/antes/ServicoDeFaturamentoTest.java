package com.design.pattenrs.adrianorabello.abstractfactory.antes;

import com.design.pattenrs.adrianorabello.abstractfactory.antes.application.ServicoDeFaturamento;
import com.design.pattenrs.adrianorabello.abstractfactory.antes.domain.DocumentoFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.antes.domain.Pais;
import com.design.pattenrs.adrianorabello.abstractfactory.antes.domain.Venda;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Abstract Factory (antes): ServicoDeFaturamento")
class ServicoDeFaturamentoTest {

    private final ServicoDeFaturamento servico = new ServicoDeFaturamento();

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("Brasil: NF-e com ICMS de 18% e valores em real")
        void brasil() {
            DocumentoFiscal doc = servico.faturar(new Venda("Ana", new BigDecimal("1000.00")), Pais.BRASIL);

            assertThat(doc.tipo()).isEqualTo("NF-e");
            assertThat(doc.imposto()).isEqualByComparingTo("180.00");
            assertThat(doc.total()).isEqualByComparingTo("1180.00");
            assertThat(doc.texto()).isEqualTo(
                    "NF-e | Cliente: Ana | Valor: R$ 1.000,00 | ICMS (18%): R$ 180,00 | Total: R$ 1.180,00");
        }

        @Test
        @DisplayName("Portugal: Fatura com IVA de 23% e valores em euro")
        void portugal() {
            DocumentoFiscal doc = servico.faturar(new Venda("Ana", new BigDecimal("1000.00")), Pais.PORTUGAL);

            assertThat(doc.tipo()).isEqualTo("Fatura");
            assertThat(doc.imposto()).isEqualByComparingTo("230.00");
            assertThat(doc.texto()).isEqualTo(
                    "Fatura | Cliente: Ana | Valor: 1.000,00 € | IVA (23%): 230,00 € | Total: 1.230,00 €");
        }

        @Test
        @DisplayName("arredonda o imposto para 2 casas com HALF_EVEN")
        void arredondamento() {
            DocumentoFiscal doc = servico.faturar(new Venda("Bia", new BigDecimal("10.25")), Pais.BRASIL);

            assertThat(doc.imposto()).isEqualByComparingTo("1.84"); // 1,845 -> 1,84
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("rejeita venda com valor zero")
        void valorZero() {
            assertThatThrownBy(() -> new Venda("Ana", BigDecimal.ZERO))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("rejeita país nulo")
        void paisNulo() {
            assertThatThrownBy(() -> servico.faturar(new Venda("Ana", BigDecimal.TEN), null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
