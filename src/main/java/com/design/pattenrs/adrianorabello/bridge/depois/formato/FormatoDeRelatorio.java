package com.design.pattenrs.adrianorabello.bridge.depois.formato;

import java.util.List;

/**
 * Papel no padrão: Implementor.
 * Operações PRIMITIVAS de escrita. Não sabe nada de vendas nem de estoque.
 */
public interface FormatoDeRelatorio {

    String titulo(String texto);

    String cabecalho(List<String> colunas);

    String linha(List<String> valores);

    String rodape(String texto);
}
