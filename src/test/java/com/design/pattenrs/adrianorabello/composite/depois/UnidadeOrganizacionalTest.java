package com.design.pattenrs.adrianorabello.composite.depois;

import com.design.pattenrs.adrianorabello.composite.depois.domain.Departamento;
import com.design.pattenrs.adrianorabello.composite.depois.domain.Funcionario;
import com.design.pattenrs.adrianorabello.composite.depois.domain.PrestadorPj;
import com.design.pattenrs.adrianorabello.composite.depois.domain.UnidadeOrganizacional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Composite (depois): custo da folha por área")
class UnidadeOrganizacionalTest {

    private final Departamento pagamentos = new Departamento("Squad Pagamentos")
            .adicionar(new Funcionario("Bruno", "Dev", new BigDecimal("12000.00")))
            .adicionar(new Funcionario("Carla", "QA", new BigDecimal("9000.00")));
    private final Departamento diretoria = new Departamento("Diretoria de Tecnologia")
            .adicionar(new Funcionario("Ana", "CTO", new BigDecimal("30000.00")))
            .adicionar(pagamentos)
            .adicionar(new Departamento("Squad Mobile")
                    .adicionar(new Funcionario("Davi", "Dev", new BigDecimal("11000.00"))));

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("custo e pessoas da diretoria inteira (recursivo)")
        void diretoria() {
            assertThat(diretoria.custoMensal()).isEqualByComparingTo("62000.00");
            assertThat(diretoria.quantidadeDePessoas()).isEqualTo(4);
        }

        @Test
        @DisplayName("custo e pessoas de um squad")
        void squad() {
            assertThat(pagamentos.custoMensal()).isEqualByComparingTo("21000.00");
            assertThat(pagamentos.quantidadeDePessoas()).isEqualTo(2);
        }

        @Test
        @DisplayName("organograma com recuo por nível")
        void organograma() {
            assertThat(diretoria.organograma()).isEqualTo("Diretoria de Tecnologia (R$ 62000.00)\n"
                    + "  Ana - CTO (R$ 30000.00)\n"
                    + "  Squad Pagamentos (R$ 21000.00)\n"
                    + "    Bruno - Dev (R$ 12000.00)\n"
                    + "    Carla - QA (R$ 9000.00)\n"
                    + "  Squad Mobile (R$ 11000.00)\n"
                    + "    Davi - Dev (R$ 11000.00)");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("departamento não pode conter a si mesmo")
        void ciclo() {
            assertThatThrownBy(() -> diretoria.adicionar(diretoria))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("salário negativo é rejeitado")
        void salarioNegativo() {
            assertThatThrownBy(() -> new Funcionario("Eva", "Dev", new BigDecimal("-1")))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: prestador PJ")
    class NovaDemanda {

        @Test
        @DisplayName("PJ entra no custo, na contagem e no organograma sem mudar Departamento")
        void prestadorPj() {
            pagamentos.adicionar(new PrestadorPj("Diego", "DevOps Ltda", new BigDecimal("15000.00")));

            assertThat(diretoria.custoMensal()).isEqualByComparingTo("77000.00");
            assertThat(diretoria.quantidadeDePessoas()).isEqualTo(5);
            assertThat(diretoria.organograma()).contains("    Diego - PJ (DevOps Ltda) (R$ 15000.00)");
        }
    }

    @Nested
    @DisplayName("Benefícios do Composite")
    class Beneficios {

        @Test
        @DisplayName("o cliente trata folha e composição do mesmo jeito")
        void tratamentoUniforme() {
            List<UnidadeOrganizacional> unidades = List.of(
                    new Funcionario("Ana", "CTO", new BigDecimal("30000.00")), pagamentos, diretoria);

            BigDecimal soma = unidades.stream().map(UnidadeOrganizacional::custoMensal).reduce(BigDecimal.ZERO, BigDecimal::add);

            assertThat(soma).isEqualByComparingTo("113000.00");
        }

        @Test
        @DisplayName("departamento vazio custa zero e não tem pessoas")
        void departamentoVazio() {
            Departamento vazio = new Departamento("Squad Novo");

            assertThat(vazio.custoMensal()).isEqualByComparingTo("0");
            assertThat(vazio.quantidadeDePessoas()).isZero();
        }
    }
}
