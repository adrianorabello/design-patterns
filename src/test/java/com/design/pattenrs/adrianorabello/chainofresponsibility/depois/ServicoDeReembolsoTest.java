package com.design.pattenrs.adrianorabello.chainofresponsibility.depois;

import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.application.ServicoDeReembolso;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Categoria;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.SolicitacaoDeReembolso;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain.Status;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao.AprovacaoPorAlcada;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao.EtapaDeAprovacao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao.PoliticaDeReembolso;
import com.design.pattenrs.adrianorabello.chainofresponsibility.depois.aprovacao.VerificacaoDeCompliance;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Chain of Responsibility (depois): aprovação de reembolso")
class ServicoDeReembolsoTest {

    private final ServicoDeReembolso servico = new ServicoDeReembolso();

    private static SolicitacaoDeReembolso solicitacao(String valor) {
        return new SolicitacaoDeReembolso("Ana", new BigDecimal(valor), Categoria.HOSPEDAGEM, false, true);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @ParameterizedTest(name = "R$ {0} → aprovado por {1}")
        @CsvSource({
                "80.00, Aprovação automática",
                "100.00, Aprovação automática",
                "100.01, Gestor",
                "1000.00, Gestor",
                "1000.01, Diretor",
                "5000.00, Diretor",
                "15000.00, CFO",
                "20000.00, CFO"
        })
        void alcadas(String valor, String responsavel) {
            Decisao decisao = servico.avaliar(solicitacao(valor));

            assertThat(decisao.status()).isEqualTo(Status.APROVADO);
            assertThat(decisao.responsavel()).isEqualTo(responsavel);
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("acima de R$ 20.000 é rejeitado pela política")
        void acimaDoLimite() {
            Decisao decisao = servico.avaliar(solicitacao("25000.00"));

            assertThat(decisao).isEqualTo(Decisao.rejeitado("Política de reembolso", "Valor acima do limite de reembolso"));
        }

        @Test
        @DisplayName("sem comprovante é rejeitado na validação, mesmo com valor baixo")
        void semComprovante() {
            Decisao decisao = servico.avaliar(new SolicitacaoDeReembolso("Ana", new BigDecimal("10"), Categoria.TRANSPORTE, false, false));

            assertThat(decisao).isEqualTo(Decisao.rejeitado("Validação", "Comprovante obrigatório"));
        }

        @Test
        @DisplayName("valor zero é inválido")
        void valorZero() {
            assertThatThrownBy(() -> solicitacao("0")).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: compliance internacional")
    class NovaDemanda {

        @Test
        @DisplayName("internacional + OUTROS é rejeitado pelo compliance")
        void internacionalOutros() {
            Decisao decisao = servico.avaliar(new SolicitacaoDeReembolso("Ana", new BigDecimal("50"), Categoria.OUTROS, true, true));

            assertThat(decisao).isEqualTo(Decisao.rejeitado("Compliance", "Categoria não permitida em viagens internacionais"));
        }

        @Test
        @DisplayName("internacional de outra categoria segue o fluxo normal")
        void internacionalHospedagem() {
            Decisao decisao = servico.avaliar(new SolicitacaoDeReembolso("Ana", new BigDecimal("3000"), Categoria.HOSPEDAGEM, true, true));

            assertThat(decisao.responsavel()).isEqualTo("Diretor");
        }
    }

    @Nested
    @DisplayName("Benefícios do Chain of Responsibility")
    class Beneficios {

        @Test
        @DisplayName("cada elo pode ser testado sozinho")
        void eloIsolado() {
            EtapaDeAprovacao compliance = new VerificacaoDeCompliance();
            compliance.seguidaDe(new PoliticaDeReembolso());

            assertThat(compliance.avaliar(solicitacao("10")).responsavel()).isEqualTo("Política de reembolso");
        }

        @Test
        @DisplayName("outra filial monta uma cadeia diferente com os mesmos elos")
        void cadeiaAlternativa() {
            EtapaDeAprovacao filialEnxuta = new AprovacaoPorAlcada("Gerente da filial", new BigDecimal("3000.00"));
            filialEnxuta.seguidaDe(new PoliticaDeReembolso());
            ServicoDeReembolso servicoDaFilial = new ServicoDeReembolso(filialEnxuta);

            assertThat(servicoDaFilial.avaliar(solicitacao("2500")).responsavel()).isEqualTo("Gerente da filial");
            assertThat(servicoDaFilial.avaliar(solicitacao("3500")).status()).isEqualTo(Status.REJEITADO);
        }
    }
}
