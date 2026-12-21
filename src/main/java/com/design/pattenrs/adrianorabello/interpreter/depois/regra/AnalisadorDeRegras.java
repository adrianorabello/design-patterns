package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import java.util.List;

/**
 * Parser (descida recursiva) que transforma o texto na árvore de Expressao.
 * Cada método corresponde a UMA regra da gramática:
 *
 *   regra      := termo ( "OU" termo )*
 *   termo      := fator ( "E" fator )*
 *   fator      := "NAO" fator | comparacao        (nova demanda: NAO)
 *   comparacao := CAMPO OPERADOR VALOR
 */
public class AnalisadorDeRegras {

    public Expressao analisar(String regra) {
        if (regra == null || regra.isBlank()) {
            throw new IllegalArgumentException("Regra vazia");
        }
        Leitor leitor = new Leitor(List.of(regra.trim().split("\\s+")));
        Expressao arvore = leitor.regra();
        if (leitor.temMais()) {
            throw new IllegalArgumentException("Texto inesperado na posição " + leitor.posicao);
        }
        return arvore;
    }

    /** Estado de uma análise (tokens + posição atual). */
    private static final class Leitor {

        private final List<String> tokens;
        private int posicao;

        private Leitor(List<String> tokens) {
            this.tokens = tokens;
        }

        Expressao regra() {
            Expressao expressao = termo();
            while (consumir("OU")) {
                expressao = new ExpressaoOu(expressao, termo()); // NonTerminal OU
            }
            return expressao;
        }

        Expressao termo() {
            Expressao expressao = fator();
            while (consumir("E")) {
                expressao = new ExpressaoE(expressao, fator());  // NonTerminal E (precedência maior)
            }
            return expressao;
        }

        Expressao fator() {
            if (consumir("NAO")) {
                return new ExpressaoNao(fator());                // NOVA DEMANDA
            }
            return comparacao();
        }

        Expressao comparacao() {
            if (posicao + 3 > tokens.size()) {
                throw new IllegalArgumentException("Condição incompleta na posição " + posicao);
            }
            Campo campo = Campo.porNome(tokens.get(posicao++));
            String operador = tokens.get(posicao++);
            String valor = tokens.get(posicao++);
            return new Comparacao(campo, operador, valor);       // Terminal
        }

        boolean consumir(String palavra) {
            if (temMais() && tokens.get(posicao).equals(palavra)) {
                posicao++;
                return true;
            }
            return false;
        }

        boolean temMais() {
            return posicao < tokens.size();
        }
    }
}
