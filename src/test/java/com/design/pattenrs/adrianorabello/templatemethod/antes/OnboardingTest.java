package com.design.pattenrs.adrianorabello.templatemethod.antes;

import com.design.pattenrs.adrianorabello.templatemethod.antes.domain.Candidato;
import com.design.pattenrs.adrianorabello.templatemethod.antes.domain.ResultadoDoOnboarding;
import com.design.pattenrs.adrianorabello.templatemethod.antes.onboarding.OnboardingDeCarro;
import com.design.pattenrs.adrianorabello.templatemethod.antes.onboarding.OnboardingDeMoto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Template Method (antes): onboarding de entregadores")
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

}
