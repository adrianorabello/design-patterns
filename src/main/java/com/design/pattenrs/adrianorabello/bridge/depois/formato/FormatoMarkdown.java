package com.design.pattenrs.adrianorabello.bridge.depois.formato;

import java.util.List;

/** Papel no padrão: ConcreteImplementor. */
public class FormatoMarkdown implements FormatoDeRelatorio {

    @Override
    public String titulo(String texto) {
        return "## " + texto;
    }

    @Override
    public String cabecalho(List<String> colunas) {
        return linha(colunas) + "\n" + "|---".repeat(colunas.size()) + "|";
    }

    @Override
    public String linha(List<String> valores) {
        return "| " + String.join(" | ", valores) + " |";
    }

    @Override
    public String rodape(String texto) {
        return "**" + texto + "**";
    }
}
