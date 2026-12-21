package com.design.pattenrs.adrianorabello.bridge.antes.relatorio;

import com.design.pattenrs.adrianorabello.bridge.antes.domain.Venda;

import java.util.ArrayList;
import java.util.List;

public class RelatorioDeVendasMarkdown extends RelatorioDeVendas {

    public RelatorioDeVendasMarkdown(List<Venda> vendas) {
        super(vendas);
    }

    @Override
    public String gerar() {
        // DOR: regras de Markdown repetidas em RelatorioDeEstoqueMarkdown.
        List<String> saida = new ArrayList<>();
        saida.add("## Relatório de Vendas");
        saida.add("| Produto | Quantidade | Total |");
        saida.add("|---|---|---|");
        for (Venda venda : vendas) {
            saida.add("| " + venda.produto() + " | " + venda.quantidade() + " | " + venda.total().toPlainString() + " |");
        }
        saida.add("**Total geral: " + totalGeral().toPlainString() + "**");
        return String.join("\n", saida);
    }
}
