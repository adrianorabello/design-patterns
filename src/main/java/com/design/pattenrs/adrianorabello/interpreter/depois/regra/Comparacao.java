package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Papel no padrão: TerminalExpression.
 * Folha da árvore: "campo operador valor". Não tem sub-expressões.
 * Valida tudo na construção, então uma árvore montada é sempre uma árvore válida.
 */
public record Comparacao(Campo campo, String operador, String valor) implements Expressao {

    private static final Set<String> OPERADORES_NUMERICOS = Set.of(">=", "<=", ">", "<", "=");

    public Comparacao {
        if (campo.numerico()) {
            if (!OPERADORES_NUMERICOS.contains(operador)) {
                throw new IllegalArgumentException("Operador inválido: " + operador);
            }
            try {
                new BigDecimal(valor);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Número inválido: " + valor);
            }
        } else if (!operador.equals("=")) {
            throw new IllegalArgumentException("Campo de texto só aceita '=': " + campo);
        }
    }

    @Override
    public boolean interpretar(Carrinho contexto) {
        Object atual = campo.lerDe(contexto); // lê a variável do Context
        if (!campo.numerico()) {
            return valor.equals(atual);
        }
        int comparacao = ((BigDecimal) atual).compareTo(new BigDecimal(valor));
        return switch (operador) {
            case ">=" -> comparacao >= 0;
            case "<=" -> comparacao <= 0;
            case ">" -> comparacao > 0;
            case "<" -> comparacao < 0;
            default -> comparacao == 0;
        };
    }

    @Override
    public String toString() {
        return campo + " " + operador + " " + valor;
    }
}
