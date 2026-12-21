package com.design.pattenrs.adrianorabello.command.depois;

import com.design.pattenrs.adrianorabello.command.depois.application.CentralDeAutomacao;
import com.design.pattenrs.adrianorabello.command.depois.comando.AjustarBrilho;
import com.design.pattenrs.adrianorabello.command.depois.comando.AjustarTemperatura;
import com.design.pattenrs.adrianorabello.command.depois.comando.Comando;
import com.design.pattenrs.adrianorabello.command.depois.comando.LigarArCondicionado;
import com.design.pattenrs.adrianorabello.command.depois.comando.LigarLampada;
import com.design.pattenrs.adrianorabello.command.depois.comando.ModoCinema;
import com.design.pattenrs.adrianorabello.command.depois.comando.PosicionarPersiana;
import com.design.pattenrs.adrianorabello.command.depois.dispositivo.ArCondicionado;
import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Lampada;
import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Persiana;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Command (depois): central de automação")
class CentralDeAutomacaoTest {

    private final Lampada luzDaSala = new Lampada("sala");
    private final ArCondicionado arDoQuarto = new ArCondicionado("quarto");
    private final Persiana persianaDaSala = new Persiana("sala");
    private final CentralDeAutomacao central = new CentralDeAutomacao();

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("ligar a luz e desfazer")
        void ligarLuz() {
            central.executar(new LigarLampada(luzDaSala));
            assertThat(luzDaSala.ligada()).isTrue();

            central.desfazer();
            assertThat(luzDaSala.ligada()).isFalse();
        }

        @Test
        @DisplayName("brilho de 100 para 30 e desfazer volta a 100")
        void brilho() {
            central.executar(new AjustarBrilho(luzDaSala, 30));
            assertThat(luzDaSala.brilho()).isEqualTo(30);

            central.desfazer();
            assertThat(luzDaSala.brilho()).isEqualTo(100);
        }

        @Test
        @DisplayName("ar: ligar + 22 °C, desfazer duas vezes volta a 24 °C desligado")
        void arCondicionado() {
            central.executar(new LigarArCondicionado(arDoQuarto));
            central.executar(new AjustarTemperatura(arDoQuarto, 22));
            assertThat(arDoQuarto.temperatura()).isEqualTo(22);

            central.desfazer();
            central.desfazer();
            assertThat(arDoQuarto.temperatura()).isEqualTo(24);
            assertThat(arDoQuarto.ligado()).isFalse();
        }

        @Test
        @DisplayName("persiana fechada e desfazer reabre")
        void persiana() {
            central.executar(new PosicionarPersiana(persianaDaSala, 0));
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
            assertThatThrownBy(() -> central.executar(new AjustarBrilho(luzDaSala, 150))).isInstanceOf(IllegalArgumentException.class);
            assertThat(central.tamanhoDoHistorico()).isZero();
        }
    }

    @Nested
    @DisplayName("Nova demanda: Modo Cinema")
    class NovaDemanda {

        @Test
        @DisplayName("um comando aplica tudo, e um único desfazer reverte tudo")
        void modoCinema() {
            ArCondicionado arDaSala = new ArCondicionado("sala");

            central.executar(ModoCinema.para(luzDaSala, persianaDaSala, arDaSala));
            assertThat(luzDaSala.brilho()).isEqualTo(10);
            assertThat(persianaDaSala.posicao()).isZero();
            assertThat(arDaSala.ligado()).isTrue();
            assertThat(arDaSala.temperatura()).isEqualTo(22);
            assertThat(central.tamanhoDoHistorico()).isEqualTo(1);

            central.desfazer();
            assertThat(luzDaSala.brilho()).isEqualTo(100);
            assertThat(persianaDaSala.posicao()).isEqualTo(100);
            assertThat(arDaSala.ligado()).isFalse();
            assertThat(arDaSala.temperatura()).isEqualTo(24);
        }
    }

    @Nested
    @DisplayName("Benefícios do Command")
    class Beneficios {

        @Test
        @DisplayName("comandos podem ser criados agora e executados depois (fila/agendamento)")
        void filaDeComandos() {
            List<Comando> agendadosParaAs18h = new ArrayList<>(List.of(
                    new LigarLampada(luzDaSala), new AjustarBrilho(luzDaSala, 60)));
            assertThat(luzDaSala.ligada()).isFalse();

            agendadosParaAs18h.forEach(central::executar);

            assertThat(luzDaSala.ligada()).isTrue();
            assertThat(luzDaSala.brilho()).isEqualTo(60);
        }

        @Test
        @DisplayName("a central aceita qualquer Comando, até um criado na hora")
        void comandoAdHoc() {
            List<String> log = new ArrayList<>();
            central.executar(new Comando() {
                public void executar() { log.add("tocou campainha"); }
                public void desfazer() { log.add("silenciou campainha"); }
            });
            central.desfazer();

            assertThat(log).containsExactly("tocou campainha", "silenciou campainha");
        }
    }
}
