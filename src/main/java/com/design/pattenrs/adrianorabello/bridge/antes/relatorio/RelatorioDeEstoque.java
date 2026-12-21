package com.design.pattenrs.adrianorabello.bridge.antes.relatorio;

import com.design.pattenrs.adrianorabello.bridge.antes.domain.ItemDeEstoque;

import java.util.List;

/** Tipo "Estoque": mesma explosão de subclasses, uma por formato. */
public abstract class RelatorioDeEstoque {

    protected final List<ItemDeEstoque> itens;

    protected RelatorioDeEstoque(List<ItemDeEstoque> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Relatório sem dados");
        }
        this.itens = List.copyOf(itens);
    }

    protected long itensParaRepor() {
        return itens.stream().filter(ItemDeEstoque::precisaRepor).count();
    }

    protected String situacao(ItemDeEstoque item) {
        return item.precisaRepor() ? "REPOR" : "OK";
    }

    public abstract String gerar();
}
