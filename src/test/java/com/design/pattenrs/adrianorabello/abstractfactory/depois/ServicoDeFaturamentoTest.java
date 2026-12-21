package com.design.pattenrs.adrianorabello.abstractfactory.depois;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.application.ServicoDeFaturamento;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.domain.DocumentoFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.domain.Pais;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.domain.Venda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FabricaFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FabricasFiscais;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.brasil.FabricaFiscalBrasil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Abstract Factory (depois): ServicoDeFaturamento")
class ServicoDeFaturamentoTest {

    private DocumentoFiscal faturar(String cliente, String valor, Pais pais) {
        return new ServicoDeFaturamento(FabricasFiscais.para(pais)).faturar(new Venda(cliente, new BigDecimal(valor)));
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("Brasil: NF-e com ICMS de 18% e valores em real")
        void brasil() {
            DocumentoFiscal doc = faturar("Ana", "1000.00", Pais.BRASIL);

            assertThat(doc.tipo()).isEqualTo("NF-e");
            assertThat(doc.imposto()).isEqualByComparingTo("180.00");
            assertThat(doc.total()).isEqualByComparingTo("1180.00");
            assertThat(doc.texto()).isEqualTo(
                    "NF-e | Cliente: Ana | Valor: R$ 1.000,00 | ICMS (18%): R$ 180,00 | Total: R$ 1.180,00");
        }

        @Test
        @DisplayName("Portugal: Fatura com IVA de 23% e valores em euro")
        void portugal() {
            DocumentoFiscal doc = faturar("Ana", "1000.00", Pais.PORTUGAL);

            assertThat(doc.tipo()).isEqualTo("Fatura");
            assertThat(doc.imposto()).isEqualByComparingTo("230.00");
            assertThat(doc.texto()).isEqualTo(
                    "Fatura | Cliente: Ana | Valor: 1.000,00 € | IVA (23%): 230,00 € | Total: 1.230,00 €");
        }

        @Test
        @DisplayName("arredonda o imposto para 2 casas com HALF_EVEN")
        void arredondamento() {
            assertThat(faturar("Bia", "10.25", Pais.BRASIL).imposto()).isEqualByComparingTo("1.84");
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
            assertThatThrownBy(() -> FabricasFiscais.para(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: México")
    class NovaDemanda {

        @Test
        @DisplayName("CFDI com IVA de 16% e pesos mexicanos, sem alterar o serviço")
        void mexico() {
            DocumentoFiscal doc = faturar("Ana", "1000.00", Pais.MEXICO);

            assertThat(doc.texto()).isEqualTo(
                    "CFDI | Cliente: Ana | Valor: $1,000.00 MXN | IVA (16%): $160.00 MXN | Total: $1,160.00 MXN");
        }
    }

    @Nested
    @DisplayName("Benefícios do Abstract Factory")
    class Beneficios {

        @Test
        @DisplayName("cada produto da família pode ser testado isoladamente")
        void produtoIsolado() {
            FabricaFiscal brasil = new FabricaFiscalBrasil();

            assertThat(brasil.criarCalculadoraDeImposto().calcular(new BigDecimal("100"))).isEqualByComparingTo("18.00");
            assertThat(brasil.criarFormatadorDeMoeda().formatar(new BigDecimal("1234.5"))).isEqualTo("R$ 1.234,50");
        }

        @Test
        @DisplayName("o serviço aceita qualquer família, inclusive uma fábrica fake de teste")
        void fabricaFake() {
            FabricaFiscal semImposto = new FabricaFiscal() {
                public CalculadoraDeImposto criarCalculadoraDeImposto() {
                    return new CalculadoraDeImposto() {
                        public String nome() { return "ISENTO"; }
                        public BigDecimal aliquota() { return BigDecimal.ZERO; }
                    };
                }
                public FormatadorDeMoeda criarFormatadorDeMoeda() { return v -> v.toPlainString(); }
                public ModeloDeDocumento criarModeloDeDocumento() { return () -> "TESTE"; }
            };

            DocumentoFiscal doc = new ServicoDeFaturamento(semImposto).faturar(new Venda("Ana", new BigDecimal("50.00")));

            assertThat(doc.texto()).isEqualTo("TESTE | Cliente: Ana | Valor: 50.00 | ISENTO (0%): 0.00 | Total: 50.00");
        }
    }
}
