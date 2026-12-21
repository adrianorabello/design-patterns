package com.design.pattenrs.adrianorabello.interpreter.depois.application;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.AnalisadorDeRegras;
import com.design.pattenrs.adrianorabello.interpreter.depois.regra.Expressao;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Papel no padrão: Client.
 * Mesma API do antes, mas a regra vira árvore UMA vez (cache) e depois só é interpretada.
 */
public class ValidadorDeCupom {

    private final AnalisadorDeRegras analisador = new AnalisadorDeRegras();
    private final Map<String, Expressao> arvoresPorRegra = new ConcurrentHashMap<>();

    public boolean aplica(String regra, Carrinho carrinho) {
        if (regra == null) {
            throw new IllegalArgumentException("Regra vazia");
        }
        Expressao arvore = arvoresPorRegra.computeIfAbsent(regra, analisador::analisar);
        return arvore.interpretar(carrinho);
    }
}
