package com.design.pattenrs.adrianorabello.adapter.depois;

import com.design.pattenrs.adrianorabello.adapter.depois.adapter.CorreiosAdapter;
import com.design.pattenrs.adrianorabello.adapter.depois.adapter.LoggiAdapter;
import com.design.pattenrs.adrianorabello.adapter.depois.adapter.TransRapidaAdapter;
import com.design.pattenrs.adrianorabello.adapter.depois.application.ServicoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Transportadora;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.correios.CorreiosWebService;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.loggi.LoggiClient;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.transrapida.TransRapidaApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@DisplayName("Adapter (depois): cotação de frete")
class ServicoDeFreteTest {

    private final ServicoDeFrete servico = new ServicoDeFrete(List.of(
            new CorreiosAdapter(new CorreiosWebService()),
            new LoggiAdapter(new LoggiClient())));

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

    @Nested
    @DisplayName("Nova demanda: TransRápida")
    class NovaDemanda {

        @Test
        @DisplayName("novo adapter entra na lista e vira o frete mais barato, sem mudar o serviço")
        void transRapida() {
            ServicoDeFrete comTransRapida = new ServicoDeFrete(List.of(
                    new CorreiosAdapter(new CorreiosWebService()),
                    new LoggiAdapter(new LoggiClient()),
                    new TransRapidaAdapter(new TransRapidaApi())));

            CotacaoDeFrete maisBarata = comTransRapida.maisBarata(new Remessa("01001-000", "20040-020", new BigDecimal("2")));

            assertThat(maisBarata.transportadora()).isEqualTo("TransRápida");
            assertThat(maisBarata.valor()).isEqualByComparingTo("18.00");
            assertThat(maisBarata.prazoEmDias()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Benefícios do Adapter")
    class Beneficios {

        @Test
        @DisplayName("cada adapter é testado sozinho, isolando a conversão")
        void adapterIsolado() {
            CotacaoDeFrete cotacao = new LoggiAdapter(new LoggiClient())
                    .cotar(new Remessa("01001-000", "01310-100", new BigDecimal("1")));

            assertThat(cotacao.valor()).isEqualByComparingTo("16.50");
            assertThat(cotacao.prazoEmDias()).isEqualTo(2);
        }

        @Test
        @DisplayName("o serviço aceita uma transportadora fake, sem nenhum SDK")
        void transportadoraFake() {
            Transportadora gratis = new Transportadora() {
                public String nome() { return "Frete Grátis"; }
                public CotacaoDeFrete cotar(Remessa r) { return new CotacaoDeFrete(nome(), BigDecimal.ZERO, 10); }
            };

            ServicoDeFrete servicoComFake = new ServicoDeFrete(List.of(gratis));

            assertThat(servicoComFake.maisBarata(new Remessa("01001-000", "20040-020", BigDecimal.ONE)).transportadora())
                    .isEqualTo("Frete Grátis");
        }
    }
}
