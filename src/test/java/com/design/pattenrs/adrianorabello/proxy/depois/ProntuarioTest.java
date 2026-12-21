package com.design.pattenrs.adrianorabello.proxy.depois;

import com.design.pattenrs.adrianorabello.proxy.depois.application.ServicoDeProntuario;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.AcessoNegadoException;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.Exame;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.Perfil;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.Prontuario;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.ProntuarioProxy;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.RegistroDeAuditoria;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.Usuario;
import com.design.pattenrs.adrianorabello.proxy.depois.infra.DadosDoProntuario;
import com.design.pattenrs.adrianorabello.proxy.depois.infra.RepositorioDeProntuarios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Proxy (depois): prontuário eletrônico")
class ProntuarioTest {

    private static final Usuario MEDICA = new Usuario("Dra. Ana", Perfil.MEDICO);
    private static final Usuario ENFERMEIRA = new Usuario("Bia", Perfil.ENFERMEIRO);
    private static final Usuario RECEPCIONISTA = new Usuario("Caio", Perfil.RECEPCIONISTA);

    private final RepositorioDeProntuarios repositorio = new RepositorioDeProntuarios();

    {
        repositorio.salvar("P1", new DadosDoProntuario("Carlos",
                List.of("Dipirona", "Penicilina"),
                List.of(new Exame("Hemograma", "Normal"), new Exame("Raio-X Tórax", "Sem alterações"))));
    }

    private final RegistroDeAuditoria auditoria = new RegistroDeAuditoria();
    private final ServicoDeProntuario servico = new ServicoDeProntuario(repositorio, auditoria);

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("médica vê alergias e exames")
        void medica() {
            Prontuario prontuario = servico.abrir(MEDICA, "P1");

            assertThat(prontuario.alergias()).containsExactly("Dipirona", "Penicilina");
            assertThat(prontuario.exames()).extracting(Exame::nome).containsExactly("Hemograma", "Raio-X Tórax");
        }

        @Test
        @DisplayName("enfermeira vê alergias")
        void enfermeira() {
            assertThat(servico.abrir(ENFERMEIRA, "P1").alergias()).contains("Dipirona");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("enfermeira não vê exames")
        void enfermeiraSemExames() {
            assertThatThrownBy(() -> servico.abrir(ENFERMEIRA, "P1").exames()).isInstanceOf(AcessoNegadoException.class);
        }

        @Test
        @DisplayName("recepcionista não vê nada, e o repositório não é acessado")
        void recepcionista() {
            assertThatThrownBy(() -> servico.abrir(RECEPCIONISTA, "P1").alergias()).isInstanceOf(AcessoNegadoException.class);
            assertThat(repositorio.carregamentos()).isZero();
        }

        @Test
        @DisplayName("paciente inexistente é rejeitado")
        void inexistente() {
            assertThatThrownBy(() -> servico.abrir(MEDICA, "P999").alergias()).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: auditoria LGPD")
    class NovaDemanda {

        @Test
        @DisplayName("acessos permitidos são registrados; acessos negados, não")
        void auditoria() {
            Prontuario daMedica = servico.abrir(MEDICA, "P1");
            daMedica.alergias();
            daMedica.exames();
            assertThatThrownBy(() -> servico.abrir(ENFERMEIRA, "P1").exames()).isInstanceOf(AcessoNegadoException.class);

            assertThat(auditoria.entradas()).containsExactly("Dra. Ana leu alergias de P1", "Dra. Ana leu exames de P1");
        }
    }

    @Nested
    @DisplayName("Benefícios do Proxy")
    class Beneficios {

        @Test
        @DisplayName("proxy virtual: abrir não carrega nada; várias leituras carregam 1 vez")
        void cargaPreguicosa() {
            Prontuario prontuario = servico.abrir(MEDICA, "P1");
            assertThat(repositorio.carregamentos()).isZero();

            prontuario.alergias();
            prontuario.exames();
            prontuario.paciente();

            assertThat(repositorio.carregamentos()).isEqualTo(1);
        }

        @Test
        @DisplayName("o proxy de proteção funciona sozinho, sem auditoria")
        void proxyIsolado() {
            Prontuario protegido = new ProntuarioProxy("P1", ENFERMEIRA, repositorio);

            assertThat(protegido.paciente()).isEqualTo("Carlos");
            assertThatThrownBy(protegido::exames).isInstanceOf(AcessoNegadoException.class);
        }
    }
}
