package com.design.pattenrs.adrianorabello.interpreter.antes.application;

import com.design.pattenrs.adrianorabello.interpreter.antes.domain.Carrinho;

import java.math.BigDecimal;

/**
 * Versão "sem padrão": a regra é interpretada "na unha", com split e switch, a cada chamada.
 */
public class ValidadorDeCupom {

    public boolean aplica(String regra, Carrinho carrinho) {
        if (regra == null || regra.isBlank()) {
            throw new IllegalArgumentException("Regra vazia");
        }
        // DOR: a precedência (E antes de OU) existe só porque o split por " OU " vem primeiro.
        for (String alternativa : regra.trim().split(" OU ")) {
            boolean todasVerdadeiras = true;
            for (String condicao : alternativa.split(" E ")) {
                if (!avaliarCondicao(condicao.trim(), carrinho)) {
                    todasVerdadeiras = false;
                    break;
                }
            }
            if (todasVerdadeiras) {
                return true;
            }
        }
        return false;
    }

    // DOR: análise sintática e avaliação misturadas. Um "NAO" teria que ser enfiado aqui no meio.
    private boolean avaliarCondicao(String condicao, Carrinho carrinho) {
        String[] partes = condicao.split("\\s+");
        if (partes.length != 3) {
            throw new IllegalArgumentException("Condição inválida: '" + condicao + "'");
        }
        String campo = partes[0];
        String operador = partes[1];
        String valor = partes[2];

        switch (campo) {
            case "total", "itens" -> {
                BigDecimal atual = campo.equals("total") ? carrinho.total() : BigDecimal.valueOf(carrinho.itens());
                BigDecimal esperado = numero(valor);
                int comparacao = atual.compareTo(esperado);
                return switch (operador) {
                    case ">=" -> comparacao >= 0;
                    case "<=" -> comparacao <= 0;
                    case ">" -> comparacao > 0;
                    case "<" -> comparacao < 0;
                    case "=" -> comparacao == 0;
                    default -> throw new IllegalArgumentException("Operador inválido: " + operador);
                };
            }
            case "categoria", "cliente" -> {
                if (!operador.equals("=")) {
                    throw new IllegalArgumentException("Campo de texto só aceita '=': " + campo);
                }
                String atual = campo.equals("categoria") ? carrinho.categoria() : carrinho.cliente();
                return valor.equals(atual);
            }
            default -> throw new IllegalArgumentException("Campo desconhecido: " + campo);
        }
    }

    private BigDecimal numero(String valor) {
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número inválido: " + valor);
        }
    }
}
