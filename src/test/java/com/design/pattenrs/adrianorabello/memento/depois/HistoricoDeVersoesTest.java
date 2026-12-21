package com.design.pattenrs.adrianorabello.memento.depois;

import com.design.pattenrs.adrianorabello.memento.depois.application.HistoricoDeVersoes;
import com.design.pattenrs.adrianorabello.memento.depois.domain.ConfiguracaoDoCarro;
import com.design.pattenrs.adrianorabello.memento.depois.domain.Cor;
import com.design.pattenrs.adrianorabello.memento.depois.domain.Motor;
import com.design.pattenrs.adrianorabello.memento.depois.domain.Opcional;
import com.design.pattenrs.adrianorabello.memento.depois.domain.Rodas;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Memento (depois): versões do configurador")
class HistoricoDeVersoesTest {

    private final ConfiguracaoDoCarro carro = new ConfiguracaoDoCarro();
    private final HistoricoDeVersoes historico = new HistoricoDeVersoes(carro);

    private void montarEconomico() {
        carro.escolherCor(Cor.PRATA);
        carro.escolherMotor(Motor.MOTOR_1_6);
        carro.adicionarOpcional(Opcional.MULTIMIDIA);
    }

    private void montarTop() {
        carro.escolherCor(Cor.PRETO);
        carro.escolherMotor(Motor.MOTOR_2_0_TURBO);
        carro.adicionarOpcional(Opcional.TETO_SOLAR);
        carro.adicionarOpcional(Opcional.BANCOS_DE_COURO);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("configuração inicial custa R$ 90.000")
        void inicial() {
            assertThat(carro.preco()).isEqualByComparingTo("90000");
        }

        @Test
        @DisplayName("salva Econômico e Top, e restaura cada um")
        void salvarERestaurar() {
            montarEconomico();
            assertThat(carro.preco()).isEqualByComparingTo("104000");
            historico.salvar("Econômico");

            montarTop();
            assertThat(carro.preco()).isEqualByComparingTo("124000");
            historico.salvar("Top");

            historico.restaurar("Econômico");
            assertThat(carro.preco()).isEqualByComparingTo("104000");
            assertThat(carro.cor()).isEqualTo(Cor.PRATA);
            assertThat(carro.motor()).isEqualTo(Motor.MOTOR_1_6);
            assertThat(carro.opcionais()).containsExactly(Opcional.MULTIMIDIA);

            historico.restaurar("Top");
            assertThat(carro.preco()).isEqualByComparingTo("124000");
            assertThat(historico.nomesDasVersoes()).containsExactly("Econômico", "Top");
        }

        @Test
        @DisplayName("alterar depois de salvar não altera a versão salva")
        void versaoIndependente() {
            montarEconomico();
            historico.salvar("Econômico");

            carro.adicionarOpcional(Opcional.BANCOS_DE_COURO);
            historico.restaurar("Econômico");

            assertThat(carro.opcionais()).containsExactly(Opcional.MULTIMIDIA);
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("restaurar versão inexistente")
        void versaoInexistente() {
            assertThatThrownBy(() -> historico.restaurar("Fantasma")).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("teto solar exige motor 1.6 ou superior")
        void tetoSolarComMotorFraco() {
            assertThatThrownBy(() -> carro.adicionarOpcional(Opcional.TETO_SOLAR)).isInstanceOf(IllegalStateException.class);

            carro.escolherMotor(Motor.MOTOR_1_6);
            carro.adicionarOpcional(Opcional.TETO_SOLAR);
            assertThatThrownBy(() -> carro.escolherMotor(Motor.MOTOR_1_0)).isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: rodas")
    class NovaDemanda {

        @Test
        @DisplayName("rodas entram no preço e na versão salva, sem mudar o HistoricoDeVersoes")
        void rodas() {
            carro.escolherRodas(Rodas.ARO_18);
            historico.salvar("Esportivo");
            carro.escolherRodas(Rodas.ARO_16);

            historico.restaurar("Esportivo");

            assertThat(carro.rodas()).isEqualTo(Rodas.ARO_18);
            assertThat(carro.preco()).isEqualByComparingTo("93000");
        }
    }

    @Nested
    @DisplayName("Benefícios do Memento")
    class Beneficios {

        @Test
        @DisplayName("o memento é opaco: nenhum método ou construtor público")
        void mementoOpaco() {
            assertThat(Arrays.stream(ConfiguracaoDoCarro.Memento.class.getDeclaredMethods()))
                    .noneMatch(m -> Modifier.isPublic(m.getModifiers()));
            assertThat(ConfiguracaoDoCarro.Memento.class.getConstructors()).isEmpty();
        }

        @Test
        @DisplayName("o Originator pode ser usado sem caretaker (salvar/restaurar direto)")
        void originatorDireto() {
            ConfiguracaoDoCarro.Memento antesDoTurbo = carro.salvar();
            carro.escolherMotor(Motor.MOTOR_2_0_TURBO);

            carro.restaurar(antesDoTurbo);

            assertThat(carro.motor()).isEqualTo(Motor.MOTOR_1_0);
        }
    }
}
