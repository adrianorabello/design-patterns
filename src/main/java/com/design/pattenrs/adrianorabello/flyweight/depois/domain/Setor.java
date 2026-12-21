package com.design.pattenrs.adrianorabello.flyweight.depois.domain;

import java.math.BigDecimal;

/**
 * Papel no padrão: Flyweight.
 * Guarda só o estado INTRÍNSECO (igual para todos os assentos do setor) e é imutável,
 * por isso pode ser compartilhado com segurança entre milhares de assentos.
 */
public record Setor(String nome, BigDecimal preco, String cor, byte[] imagemDaVisao) {

    /**
     * Operação do flyweight: recebe o estado EXTRÍNSECO (fila, número, ocupado) por parâmetro,
     * porque esses dados não moram aqui.
     */
    public String desenhar(String fila, int numero, boolean ocupado) {
        return "[" + cor + "] " + fila + "-" + numero + (ocupado ? " ocupado" : " livre");
    }

    public int tamanhoDaImagem() {
        return imagemDaVisao.length;
    }
}
