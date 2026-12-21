package com.design.pattenrs.adrianorabello.command.antes;

import com.design.pattenrs.adrianorabello.command.antes.application.CentralDeAutomacao;
import com.design.pattenrs.adrianorabello.command.antes.dispositivo.ArCondicionado;
import com.design.pattenrs.adrianorabello.command.antes.dispositivo.Lampada;
import com.design.pattenrs.adrianorabello.command.antes.dispositivo.Persiana;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Command (antes): central de automação")
class CentralDeAutomacaoTest {

    private final Lampada luzDaSala = new Lampada("sala");
    private final ArCondicionado arDoQuarto = new ArCondicionado("quarto");
    private final Persiana persianaDaSala = new Persiana("sala");
    private final CentralDeAutomacao central = new CentralDeAutomacao();

    {
        central.instalar(luzDaSala);
        central.instalar(arDoQuarto);
        central.instalar(persianaDaSala);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("ligar a luz e desfazer")
        void ligarLuz() {
            central.executar("LUZ_LIGAR", "sala");
            assertThat(luzDaSala.ligada()).isTrue();

            central.desfazer();
            assertThat(luzDaSala.ligada()).isFalse();
        }

        @Test
        @DisplayName("brilho de 100 para 30 e desfazer volta a 100")
        void brilho() {
            central.executar("LUZ_BRILHO", "sala", 30);
            assertThat(luzDaSala.brilho()).isEqualTo(30);

            central.desfazer();
            assertThat(luzDaSala.brilho()).isEqualTo(100);
        }

        @Test
        @DisplayName("ar: ligar + 22 °C, desfazer duas vezes volta a 24 °C desligado")
        void arCondicionado() {
            central.executar("AR_LIGAR", "quarto");
            central.executar("AR_TEMPERATURA", "quarto", 22);
            assertThat(arDoQuarto.temperatura()).isEqualTo(22);

            central.desfazer();
            central.desfazer();
            assertThat(arDoQuarto.temperatura()).isEqualTo(24);
            assertThat(arDoQuarto.ligado()).isFalse();
        }

        @Test
        @DisplayName("persiana fechada e desfazer reabre")
        void persiana() {
            central.executar("PERSIANA_POSICAO", "sala", 0);
            central.desfazer();

            assertThat(persianaDaSala.posicao()).isEqualTo(100);
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("desfazer sem histórico")
        void semHistorico() {
            assertThatThrownBy(central::desfazer).isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("brilho 150 é rejeitado e não entra no histórico")
        void brilhoInvalido() {
            assertThatThrownBy(() -> central.executar("LUZ_BRILHO", "sala", 150)).isInstanceOf(IllegalArgumentException.class);
            assertThat(central.tamanhoDoHistorico()).isZero();
        }

        @Test
        @DisplayName("DOR: erro de digitação na ação só aparece em runtime")
        void acaoDigitadaErrado() {
            assertThatThrownBy(() -> central.executar("LUZ_LIGRA", "sala")).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
