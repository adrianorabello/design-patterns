package com.design.pattenrs.adrianorabello.bridge.depois.formato;

import java.util.List;

/** Papel no padrão: ConcreteImplementor. As regras de CSV existem só aqui, uma única vez. */
public class FormatoCsv implements FormatoDeRelatorio {

    @Override
    public String titulo(String texto) {
        return "# " + texto;
    }

    @Override
    public String cabecalho(List<String> colunas) {
        return String.join(";", colunas);
    }

    @Override
    public String linha(List<String> valores) {
        return String.join(";", valores);
    }

    @Override
    public String rodape(String texto) {
        return "# " + texto;
    }
}
