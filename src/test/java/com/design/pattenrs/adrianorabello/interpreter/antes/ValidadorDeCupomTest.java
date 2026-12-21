package com.design.pattenrs.adrianorabello.interpreter.antes;

import com.design.pattenrs.adrianorabello.interpreter.antes.application.ValidadorDeCupom;
import com.design.pattenrs.adrianorabello.interpreter.antes.domain.Carrinho;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Interpreter (antes): regras de cupom")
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

}
