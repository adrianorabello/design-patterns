package com.design.pattenrs.adrianorabello.composite.depois.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Papel no padrão: Component.
 * Interface comum a folhas (pessoas) e composições (departamentos).
 * O cliente nunca precisa saber com qual dos dois está falando.
 */
public interface UnidadeOrganizacional {

    String nome();

    BigDecimal custoMensal();

    int quantidadeDePessoas();

    /** Linhas do organograma a partir deste nó, com recuo de 2 espaços por nível. */
    List<String> organograma(int nivel);

    default String organograma() {
        return String.join("\n", organograma(0));
    }
}
