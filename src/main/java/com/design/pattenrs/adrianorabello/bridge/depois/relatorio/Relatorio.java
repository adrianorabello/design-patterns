package com.design.pattenrs.adrianorabello.bridge.depois.relatorio;

import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoDeRelatorio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Papel no padrão: Abstraction.
 * Sabe a ESTRUTURA de um relatório (título, cabeçalho, linhas, rodapé)
 * e delega o "como escrever" para o Implementor pela ponte (o campo formato).
 */
public abstract class Relatorio {

    // A "ponte": composição no lugar de herança. O formato pode ser qualquer ConcreteImplementor.
    protected final FormatoDeRelatorio formato;

    protected Relatorio(FormatoDeRelatorio formato) {
        this.formato = Objects.requireNonNull(formato, "Formato é obrigatório");
    }

    public final String gerar() {
        List<List<String>> linhas = linhas();
        if (linhas.isEmpty()) {
            throw new IllegalArgumentException("Relatório sem dados");
        }
        List<String> saida = new ArrayList<>();
        // A abstração decide O QUE vai no relatório; o formato decide COMO cada parte é escrita.
        saida.add(formato.titulo(titulo()));
        saida.add(formato.cabecalho(colunas()));
        linhas.forEach(linha -> saida.add(formato.linha(linha)));
        saida.add(formato.rodape(rodape()));
        return String.join("\n", saida);
    }

    protected abstract String titulo();

    protected abstract List<String> colunas();

    protected abstract List<List<String>> linhas();

    protected abstract String rodape();
}
