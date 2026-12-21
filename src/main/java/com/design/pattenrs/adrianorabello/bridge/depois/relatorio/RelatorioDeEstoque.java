package com.design.pattenrs.adrianorabello.bridge.depois.relatorio;

import com.design.pattenrs.adrianorabello.bridge.depois.domain.ItemDeEstoque;
import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoDeRelatorio;

import java.util.List;

/** Papel no padrão: RefinedAbstraction. */
public class RelatorioDeEstoque extends Relatorio {

    private final List<ItemDeEstoque> itens;

    public RelatorioDeEstoque(List<ItemDeEstoque> itens, FormatoDeRelatorio formato) {
        super(formato);
        this.itens = itens == null ? List.of() : List.copyOf(itens);
    }

    @Override
    protected String titulo() {
        return "Relatório de Estoque";
    }

    @Override
    protected List<String> colunas() {
        return List.of("Produto", "Quantidade", "Situação");
    }

    @Override
    protected List<List<String>> linhas() {
        return itens.stream()
                .map(i -> List.of(i.produto(), String.valueOf(i.quantidade()), i.precisaRepor() ? "REPOR" : "OK"))
                .toList();
    }

    @Override
    protected String rodape() {
        return "Itens para repor: " + itens.stream().filter(ItemDeEstoque::precisaRepor).count();
    }
}
