package com.design.pattenrs.adrianorabello.interpreter.depois.regra;

import com.design.pattenrs.adrianorabello.interpreter.depois.domain.Carrinho;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.function.Function;

/** Vocabulário da linguagem: quais variáveis existem, de que tipo e como lê-las do Context. */
public enum Campo {

    TOTAL("total", true, Carrinho::total),
    ITENS("itens", true, c -> BigDecimal.valueOf(c.itens())),
    CATEGORIA("categoria", false, Carrinho::categoria),
    CLIENTE("cliente", false, Carrinho::cliente);

    private final String nome;
    private final boolean numerico;
    private final Function<Carrinho, Object> leitor;

    Campo(String nome, boolean numerico, Function<Carrinho, Object> leitor) {
        this.nome = nome;
        this.numerico = numerico;
        this.leitor = leitor;
    }

    public static Campo porNome(String nome) {
        return Arrays.stream(values())
                .filter(c -> c.nome.equals(nome))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Campo desconhecido: " + nome));
    }

    public boolean numerico() {
        return numerico;
    }

    public Object lerDe(Carrinho carrinho) {
        return leitor.apply(carrinho);
    }

    @Override
    public String toString() {
        return nome;
    }
}
