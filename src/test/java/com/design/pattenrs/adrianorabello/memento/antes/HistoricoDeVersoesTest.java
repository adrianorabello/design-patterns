package com.design.pattenrs.adrianorabello.memento.antes;

import com.design.pattenrs.adrianorabello.memento.antes.application.HistoricoDeVersoes;
import com.design.pattenrs.adrianorabello.memento.antes.domain.ConfiguracaoDoCarro;
import com.design.pattenrs.adrianorabello.memento.antes.domain.Cor;
import com.design.pattenrs.adrianorabello.memento.antes.domain.Motor;
import com.design.pattenrs.adrianorabello.memento.antes.domain.Opcional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Memento (antes): versões do configurador")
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
            assertThat(carro.getCor()).isEqualTo(Cor.PRATA);
            assertThat(carro.getMotor()).isEqualTo(Motor.MOTOR_1_6);
            assertThat(carro.getOpcionais()).containsExactly(Opcional.MULTIMIDIA);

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

            assertThat(carro.getOpcionais()).containsExactly(Opcional.MULTIMIDIA);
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
    @DisplayName("Encapsulamento quebrado (a dor)")
    class EncapsulamentoQuebrado {

        @Test
        @DisplayName("o setter público existe só para o histórico, mas permite furar a regra do teto solar")
        void setterFuraRegra() {
            carro.escolherMotor(Motor.MOTOR_1_6);
            carro.adicionarOpcional(Opcional.TETO_SOLAR);

            carro.setMotor(Motor.MOTOR_1_0); // nenhuma exceção: estado inválido!

            assertThat(carro.getMotor()).isEqualTo(Motor.MOTOR_1_0);
            assertThat(carro.getOpcionais()).contains(Opcional.TETO_SOLAR);
        }
    }
}
