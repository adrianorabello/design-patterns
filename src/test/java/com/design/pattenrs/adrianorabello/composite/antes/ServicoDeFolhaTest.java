package com.design.pattenrs.adrianorabello.composite.antes;

import com.design.pattenrs.adrianorabello.composite.antes.application.ServicoDeFolha;
import com.design.pattenrs.adrianorabello.composite.antes.domain.Departamento;
import com.design.pattenrs.adrianorabello.composite.antes.domain.Funcionario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Composite (antes): custo da folha por área")
class ServicoDeFolhaTest {

    private final ServicoDeFolha servico = new ServicoDeFolha();
    private final Departamento pagamentos = new Departamento("Squad Pagamentos")
            .adicionarFuncionario(new Funcionario("Bruno", "Dev", new BigDecimal("12000.00")))
            .adicionarFuncionario(new Funcionario("Carla", "QA", new BigDecimal("9000.00")));
    private final Departamento diretoria = new Departamento("Diretoria de Tecnologia")
            .adicionarFuncionario(new Funcionario("Ana", "CTO", new BigDecimal("30000.00")))
            .adicionarSubdepartamento(pagamentos)
            .adicionarSubdepartamento(new Departamento("Squad Mobile")
                    .adicionarFuncionario(new Funcionario("Davi", "Dev", new BigDecimal("11000.00"))));

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("custo e pessoas da diretoria inteira (recursivo)")
        void diretoria() {
            assertThat(servico.custoMensal(diretoria)).isEqualByComparingTo("62000.00");
            assertThat(servico.quantidadeDePessoas(diretoria)).isEqualTo(4);
        }

        @Test
        @DisplayName("custo e pessoas de um squad")
        void squad() {
            assertThat(servico.custoMensal(pagamentos)).isEqualByComparingTo("21000.00");
            assertThat(servico.quantidadeDePessoas(pagamentos)).isEqualTo(2);
        }

        @Test
        @DisplayName("organograma com recuo por nível")
        void organograma() {
            assertThat(servico.organograma(diretoria)).isEqualTo("Diretoria de Tecnologia (R$ 62000.00)\n"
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
            assertThatThrownBy(() -> diretoria.adicionarSubdepartamento(diretoria))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("salário negativo é rejeitado")
        void salarioNegativo() {
            assertThatThrownBy(() -> new Funcionario("Eva", "Dev", new BigDecimal("-1")))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
