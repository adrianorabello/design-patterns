package com.design.pattenrs.adrianorabello.templatemethod.depois;

import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.Candidato;
import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.ResultadoDoOnboarding;
import com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding.OnboardingDeCarro;
import com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding.OnboardingDeMoto;
import com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding.OnboardingDeBicicleta;
import com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding.OnboardingDeEntregador;

import java.lang.reflect.Modifier;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Template Method (depois): onboarding de entregadores")
class OnboardingTest {

    private final OnboardingDeCarro carro = new OnboardingDeCarro();
    private final OnboardingDeMoto moto = new OnboardingDeMoto();

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("carro aprovado: 5 etapas e raio de 30 km")
        void carroAprovado() {
            ResultadoDoOnboarding resultado = carro.executar(new Candidato("Ana", true, "B", 2018));

            assertThat(resultado.aprovado()).isTrue();
            assertThat(resultado.raioKm()).isEqualTo(30);
            assertThat(resultado.etapasConcluidas()).containsExactly(
                    "Documentos validados", "Antecedentes verificados", "Veículo vistoriado",
                    "Área definida: 30 km", "Cadastro ativado");
        }

        @Test
        @DisplayName("moto aprovada com CNH AB: raio de 15 km")
        void motoAprovada() {
            ResultadoDoOnboarding resultado = moto.executar(new Candidato("Beto", true, "AB", 2020));

            assertThat(resultado.aprovado()).isTrue();
            assertThat(resultado.raioKm()).isEqualTo(15);
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("carro sem CNH B é reprovado logo na 1ª etapa")
        void carroSemCnhB() {
            ResultadoDoOnboarding resultado = carro.executar(new Candidato("Ana", true, "A", 2018));

            assertThat(resultado.aprovado()).isFalse();
            assertThat(resultado.motivo()).isEqualTo("CNH categoria B obrigatória");
            assertThat(resultado.etapasConcluidas()).isEmpty();
        }

        @Test
        @DisplayName("moto com antecedentes pendentes para na 2ª etapa")
        void motoComAntecedentes() {
            ResultadoDoOnboarding resultado = moto.executar(new Candidato("Beto", false, "A", 2020));

            assertThat(resultado.motivo()).isEqualTo("Antecedentes criminais pendentes");
            assertThat(resultado.etapasConcluidas()).containsExactly("Documentos validados");
        }

        @Test
        @DisplayName("carro 2010 reprovado na vistoria")
        void carroAntigo() {
            ResultadoDoOnboarding resultado = carro.executar(new Candidato("Ana", true, "B", 2010));

            assertThat(resultado.motivo()).isEqualTo("Veículo anterior a 2012");
            assertThat(resultado.etapasConcluidas()).containsExactly("Documentos validados", "Antecedentes verificados");
        }

        @Test
        @DisplayName("candidato sem nome é inválido")
        void semNome() {
            assertThatThrownBy(() -> new Candidato(" ", true, "B", 2018)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: bicicleta")
    class NovaDemanda {

        private final OnboardingDeBicicleta bicicleta = new OnboardingDeBicicleta();

        @Test
        @DisplayName("aprovada sem CNH e sem vistoria, raio de 5 km")
        void bicicletaAprovada() {
            ResultadoDoOnboarding resultado = bicicleta.executar(new Candidato("Caio", true, null, 0));

            assertThat(resultado.aprovado()).isTrue();
            assertThat(resultado.etapasConcluidas()).containsExactly(
                    "Documentos validados", "Antecedentes verificados", "Área definida: 5 km", "Cadastro ativado");
        }

        @Test
        @DisplayName("a checagem de antecedentes vem de graça da superclasse")
        void bicicletaComAntecedentes() {
            assertThat(bicicleta.executar(new Candidato("Caio", false, null, 0)).motivo())
                    .isEqualTo("Antecedentes criminais pendentes");
        }
    }

    @Nested
    @DisplayName("Benefícios do Template Method")
    class Beneficios {

        @Test
        @DisplayName("o template method é final: nenhuma subclasse altera a ordem das etapas")
        void templateFinal() throws NoSuchMethodException {
            int modificadores = OnboardingDeEntregador.class.getMethod("executar", Candidato.class).getModifiers();

            assertThat(Modifier.isFinal(modificadores)).isTrue();
        }

        @Test
        @DisplayName("um fluxo novo (patinete, de teste) só implementa os passos variáveis")
        void subclasseDeTeste() {
            OnboardingDeEntregador patinete = new OnboardingDeEntregador() {
                protected Optional<String> validarHabilitacao(Candidato c) { return Optional.empty(); }
                protected int anoMinimoDoVeiculo() { return 2022; }
                protected int raioDeAtuacaoKm() { return 3; }
            };

            assertThat(patinete.executar(new Candidato("Duda", true, null, 2021)).motivo()).isEqualTo("Veículo anterior a 2022");
            assertThat(patinete.executar(new Candidato("Duda", true, null, 2023)).raioKm()).isEqualTo(3);
        }
    }
}
