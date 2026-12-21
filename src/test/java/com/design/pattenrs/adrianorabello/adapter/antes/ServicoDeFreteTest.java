package com.design.pattenrs.adrianorabello.adapter.antes;

import com.design.pattenrs.adrianorabello.adapter.antes.application.ServicoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.antes.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.antes.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.antes.infra.correios.CorreiosWebService;
import com.design.pattenrs.adrianorabello.adapter.antes.infra.loggi.LoggiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@DisplayName("Adapter (antes): cotação de frete")
class ServicoDeFreteTest {

    private final ServicoDeFrete servico = new ServicoDeFrete(new CorreiosWebService(), new LoggiClient());

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("regiões diferentes: Correios R$ 19,00/8 dias e Loggi R$ 21,00/4 dias")
        void regioesDiferentes() {
            Remessa remessa = new Remessa("01001-000", "20040-020", new BigDecimal("2"));

            assertThat(servico.cotar(remessa))
                    .extracting(CotacaoDeFrete::transportadora, c -> c.valor().toPlainString(), CotacaoDeFrete::prazoEmDias)
                    .containsExactly(tuple("Correios", "19.00", 8), tuple("Loggi", "21.00", 4));
        }

        @Test
        @DisplayName("mesma região: prazos menores")
        void mesmaRegiao() {
            Remessa remessa = new Remessa("01001-000", "04500-000", new BigDecimal("2"));

            assertThat(servico.cotar(remessa)).extracting(CotacaoDeFrete::prazoEmDias).containsExactly(5, 2);
        }

        @Test
        @DisplayName("mais barata é a dos Correios")
        void maisBarata() {
            Remessa remessa = new Remessa("01001-000", "20040-020", new BigDecimal("2"));

            assertThat(servico.maisBarata(remessa).transportadora()).isEqualTo("Correios");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("CEP sem hífen é rejeitado")
        void cepInvalido() {
            assertThatThrownBy(() -> new Remessa("01001000", "20040-020", BigDecimal.ONE))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("peso zero é rejeitado")
        void pesoZero() {
            assertThatThrownBy(() -> new Remessa("01001-000", "20040-020", BigDecimal.ZERO))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
