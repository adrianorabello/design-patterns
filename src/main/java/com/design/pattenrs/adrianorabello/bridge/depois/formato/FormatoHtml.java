package com.design.pattenrs.adrianorabello.bridge.depois.formato;

import java.util.List;

/**
 * Papel no padrão: ConcreteImplementor.
 * NOVA DEMANDA: um formato novo é UMA classe e já serve para todos os tipos de relatório.
 */
public class FormatoHtml implements FormatoDeRelatorio {

    @Override
    public String titulo(String texto) {
        return "<h2>" + texto + "</h2>";
    }

    @Override
    public String cabecalho(List<String> colunas) {
        return "<table>\n<tr><th>" + String.join("</th><th>", colunas) + "</th></tr>";
    }

    @Override
    public String linha(List<String> valores) {
        return "<tr><td>" + String.join("</td><td>", valores) + "</td></tr>";
    }

    @Override
    public String rodape(String texto) {
        return "</table>\n<p>" + texto + "</p>";
    }
}
