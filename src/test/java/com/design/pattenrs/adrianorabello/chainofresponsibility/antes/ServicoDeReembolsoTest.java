package com.design.pattenrs.adrianorabello.chainofresponsibility.antes;

import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.application.ServicoDeReembolso;
import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.domain.Categoria;
import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.domain.Decisao;
import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.domain.SolicitacaoDeReembolso;
import com.design.pattenrs.adrianorabello.chainofresponsibility.antes.domain.Status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Chain of Responsibility (antes): aprovação de reembolso")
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

}
