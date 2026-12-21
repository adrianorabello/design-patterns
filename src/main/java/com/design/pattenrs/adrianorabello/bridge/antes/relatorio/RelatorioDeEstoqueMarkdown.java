package com.design.pattenrs.adrianorabello.bridge.antes.relatorio;

import com.design.pattenrs.adrianorabello.bridge.antes.domain.ItemDeEstoque;

import java.util.ArrayList;
import java.util.List;

public class RelatorioDeEstoqueMarkdown extends RelatorioDeEstoque {

    public RelatorioDeEstoqueMarkdown(List<ItemDeEstoque> itens) {
        super(itens);
    }

    @Override
    public String gerar() {
        List<String> saida = new ArrayList<>();
        saida.add("## Relatório de Estoque");
        saida.add("| Produto | Quantidade | Situação |");
        saida.add("|---|---|---|");
        for (ItemDeEstoque item : itens) {
            saida.add("| " + item.produto() + " | " + item.quantidade() + " | " + situacao(item) + " |");
        }
        saida.add("**Itens para repor: " + itensParaRepor() + "**");
        return String.join("\n", saida);
    }
}
