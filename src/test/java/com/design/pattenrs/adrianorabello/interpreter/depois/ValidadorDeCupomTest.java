package com.design.pattenrs.adrianorabello.interpreter.depois;

import com.design.pattenrs.adrianorabello.interpreter.depois.application.ValidadorDeCupom;
import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.AnalisadorDeRegras;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.Campo;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.Comparacao;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.Expressao;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.ExpressaoE;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.ExpressaoNao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Interpreter (depois): regras de cupom")
class ValidadorDeCupomTest {

    private final ValidadorDeCupom validador = new ValidadorDeCupom();

    private static Carrinho carrinho(String total, String categoria, String cliente, int itens) {
        return new Carrinho(new BigDecimal(total), categoria, cliente, itens);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @ParameterizedTest(name = "[{0}] total={1} cat={2} cli={3} itens={4} → {5}")
        @CsvSource(delimiter = '|', value = {
                "total >= 200                              | 250 | LIVROS      | NORMAL | 1 | true",
                "total >= 200                              | 150 | LIVROS      | NORMAL | 1 | false",
                "total >= 100 E categoria = ELETRONICOS    | 120 | ELETRONICOS | NORMAL | 1 | true",
                "total >= 100 E categoria = ELETRONICOS    | 120 | LIVROS      | NORMAL | 1 | false",
                "cliente = VIP OU total > 500 E itens >= 3 | 50  | LIVROS      | VIP    | 1 | true",
                "cliente = VIP OU total > 500 E itens >= 3 | 600 | LIVROS      | NORMAL | 3 | true",
                "cliente = VIP OU total > 500 E itens >= 3 | 600 | LIVROS      | NORMAL | 2 | false"
        })
        void regras(String regra, String total, String categoria, String cliente, int itens, boolean esperado) {
            assertThat(validador.aplica(regra, carrinho(total, categoria, cliente, itens))).isEqualTo(esperado);
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @ParameterizedTest(name = "regra inválida: [{0}]")
        @ValueSource(strings = {"total >=", "peso > 10", "categoria > ELETRONICOS", "total >= abc", "   "})
        void regraInvalida(String regra) {
            assertThatThrownBy(() -> validador.aplica(regra, carrinho("100", "LIVROS", "NORMAL", 1)))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: operador NAO")
    class NovaDemanda {

        @Test
        @DisplayName("total >= 100 E NAO categoria = LIVROS")
        void nao() {
            String regra = "total >= 100 E NAO categoria = LIVROS";

            assertThat(validador.aplica(regra, carrinho("150", "ELETRONICOS", "NORMAL", 1))).isTrue();
            assertThat(validador.aplica(regra, carrinho("150", "LIVROS", "NORMAL", 1))).isFalse();
        }
    }

    @Nested
    @DisplayName("Benefícios do Interpreter")
    class Beneficios {

        @Test
        @DisplayName("o parser respeita a precedência: E agrupa antes de OU")
        void precedencia() {
            Expressao arvore = new AnalisadorDeRegras().analisar("cliente = VIP OU total > 500 E itens >= 3");

            assertThat(arvore).hasToString("(cliente = VIP OU (total > 500 E itens >= 3))");
        }

        @Test
        @DisplayName("a árvore pode ser montada à mão, sem texto, e interpretada")
        void arvoreManual() {
            Expressao naoLivrosCaros = new ExpressaoE(
                    new Comparacao(Campo.TOTAL, ">", "1000"),
                    new ExpressaoNao(new Comparacao(Campo.CATEGORIA, "=", "LIVROS")));

            assertThat(naoLivrosCaros.interpretar(carrinho("1500", "ELETRONICOS", "NORMAL", 1))).isTrue();
            assertThat(naoLivrosCaros.interpretar(carrinho("1500", "LIVROS", "NORMAL", 1))).isFalse();
        }
    }
}
