package com.design.pattenrs.adrianorabello.state.depois;

import com.design.pattenrs.adrianorabello.state.depois.domain.Chamado;
import com.design.pattenrs.adrianorabello.state.depois.domain.estado.Fechado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.design.pattenrs.adrianorabello.state.depois.domain.Status.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("State (depois): ciclo de vida do chamado")
class ChamadoTest {

    private final Chamado chamado = new Chamado("Impressora da UTI não imprime");

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("ciclo completo com pedido de informação ao cliente")
        void cicloCompleto() {
            chamado.atender("Bia");
            chamado.solicitarInformacao();
            chamado.responderCliente();
            chamado.resolver("Driver reinstalado");
            chamado.fechar();

            assertThat(chamado.status()).isEqualTo(FECHADO);
            assertThat(chamado.historico()).containsExactly(
                    ABERTO, EM_ATENDIMENTO, AGUARDANDO_CLIENTE, EM_ATENDIMENTO, RESOLVIDO, FECHADO);
        }

        @Test
        @DisplayName("reabrir mantém o agente e limpa a solução")
        void reabrir() {
            chamado.atender("Bia");
            chamado.resolver("Driver reinstalado");

            chamado.reabrir();

            assertThat(chamado.status()).isEqualTo(EM_ATENDIMENTO);
            assertThat(chamado.agente()).isEqualTo("Bia");
            assertThat(chamado.solucao()).isNull();
        }

        @Test
        @DisplayName("SLA muda conforme o estado")
        void sla() {
            assertThat(chamado.sla()).isEqualTo("4h para primeiro atendimento");
            chamado.atender("Bia");
            assertThat(chamado.sla()).isEqualTo("24h para solução");
            chamado.solicitarInformacao();
            assertThat(chamado.sla()).isEqualTo("pausado");
            chamado.responderCliente();
            chamado.resolver("ok");
            assertThat(chamado.sla()).isEqualTo("fecha automaticamente em 72h");
            chamado.fechar();
            assertThat(chamado.sla()).isEqualTo("encerrado");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("não resolve chamado que ninguém atendeu")
        void resolverAberto() {
            assertThatThrownBy(() -> chamado.resolver("x"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Não é possível resolver um chamado ABERTO");
        }

        @Test
        @DisplayName("não fecha chamado em atendimento")
        void fecharEmAtendimento() {
            chamado.atender("Bia");

            assertThatThrownBy(chamado::fechar).isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("não reabre chamado fechado")
        void reabrirFechado() {
            chamado.atender("Bia");
            chamado.resolver("ok");
            chamado.fechar();

            assertThatThrownBy(chamado::reabrir).isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("atender exige agente")
        void agenteVazio() {
            assertThatThrownBy(() -> chamado.atender(" ")).isInstanceOf(IllegalArgumentException.class);
            assertThat(chamado.status()).isEqualTo(ABERTO);
        }
    }

    @Nested
    @DisplayName("Nova demanda: escalar para o nível 2")
    class NovaDemanda {

        @Test
        @DisplayName("EM_ATENDIMENTO → ESCALADO → RESOLVIDO, com SLA próprio")
        void escalar() {
            chamado.atender("Bia");
            chamado.escalar();
            assertThat(chamado.status()).isEqualTo(ESCALADO);
            assertThat(chamado.sla()).isEqualTo("8h com especialista");

            chamado.resolver("Placa trocada pelo especialista");
            assertThat(chamado.status()).isEqualTo(RESOLVIDO);
        }

        @Test
        @DisplayName("em ESCALADO não se pede informação ao cliente; e ABERTO não pode ser escalado")
        void restricoes() {
            assertThatThrownBy(chamado::escalar).isInstanceOf(IllegalStateException.class);

            chamado.atender("Bia");
            chamado.escalar();
            assertThatThrownBy(chamado::solicitarInformacao)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Não é possível solicitar informação em um chamado ESCALADO");
        }
    }

    @Nested
    @DisplayName("Benefícios do State")
    class Beneficios {

        @Test
        @DisplayName("cada estado é testável sozinho: Fechado nega tudo")
        void estadoIsolado() {
            Fechado fechado = new Fechado();

            assertThatThrownBy(() -> fechado.reabrir(chamado)).isInstanceOf(IllegalStateException.class);
            assertThatThrownBy(() -> fechado.atender(chamado, "Bia")).isInstanceOf(IllegalStateException.class);
            assertThat(fechado.sla()).isEqualTo("encerrado");
        }
    }
}
