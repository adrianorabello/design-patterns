package com.design.pattenrs.adrianorabello.proxy.antes;

import com.design.pattenrs.adrianorabello.proxy.antes.application.ServicoDeProntuario;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.AcessoNegadoException;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.Exame;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.Perfil;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.Usuario;
import com.design.pattenrs.adrianorabello.proxy.antes.infra.DadosDoProntuario;
import com.design.pattenrs.adrianorabello.proxy.antes.infra.RepositorioDeProntuarios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Proxy (antes): prontuário eletrônico")
class ServicoDeProntuarioTest {

    private static final Usuario MEDICA = new Usuario("Dra. Ana", Perfil.MEDICO);
    private static final Usuario ENFERMEIRA = new Usuario("Bia", Perfil.ENFERMEIRO);
    private static final Usuario RECEPCIONISTA = new Usuario("Caio", Perfil.RECEPCIONISTA);

    private final RepositorioDeProntuarios repositorio = new RepositorioDeProntuarios();

    {
        repositorio.salvar("P1", new DadosDoProntuario("Carlos",
                List.of("Dipirona", "Penicilina"),
                List.of(new Exame("Hemograma", "Normal"), new Exame("Raio-X Tórax", "Sem alterações"))));
    }

    private final ServicoDeProntuario servico = new ServicoDeProntuario(repositorio);

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("médica vê alergias e exames")
        void medica() {
            assertThat(servico.consultarAlergias(MEDICA, "P1")).containsExactly("Dipirona", "Penicilina");
            assertThat(servico.consultarExames(MEDICA, "P1")).extracting(Exame::nome).containsExactly("Hemograma", "Raio-X Tórax");
        }

        @Test
        @DisplayName("enfermeira vê alergias")
        void enfermeira() {
            assertThat(servico.consultarAlergias(ENFERMEIRA, "P1")).contains("Dipirona");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("enfermeira não vê exames")
        void enfermeiraSemExames() {
            assertThatThrownBy(() -> servico.consultarExames(ENFERMEIRA, "P1")).isInstanceOf(AcessoNegadoException.class);
        }

        @Test
        @DisplayName("recepcionista não vê nada, e o repositório não é acessado")
        void recepcionista() {
            assertThatThrownBy(() -> servico.consultarAlergias(RECEPCIONISTA, "P1")).isInstanceOf(AcessoNegadoException.class);
            assertThat(repositorio.carregamentos()).isZero();
        }

        @Test
        @DisplayName("paciente inexistente é rejeitado")
        void inexistente() {
            assertThatThrownBy(() -> servico.consultarAlergias(MEDICA, "P999")).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Custo de carga (a dor)")
    class CustoDeCarga {

        @Test
        @DisplayName("ler alergias e depois exames recarrega o prontuário 2 vezes")
        void recargaACadaConsulta() {
            servico.consultarAlergias(MEDICA, "P1");
            servico.consultarExames(MEDICA, "P1");

            assertThat(repositorio.carregamentos()).isEqualTo(2);
        }
    }
}
