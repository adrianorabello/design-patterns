package com.design.pattenrs.adrianorabello.bridge.depois.relatorio;

import com.design.pattenrs.adrianorabello.bridge.depois.domain.Venda;
import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoDeRelatorio;

import java.math.BigDecimal;
import java.util.List;

/** Papel no padrão: RefinedAbstraction. Só conhece o conteúdo de vendas, nenhum formato. */
public class RelatorioDeVendas extends Relatorio {

    private final List<Venda> vendas;

    public RelatorioDeVendas(List<Venda> vendas, FormatoDeRelatorio formato) {
        super(formato);
        this.vendas = vendas == null ? List.of() : List.copyOf(vendas);
    }

    @Override
    protected String titulo() {
        return "Relatório de Vendas";
    }

    @Override
    protected List<String> colunas() {
        return List.of("Produto", "Quantidade", "Total");
    }

    @Override
    protected List<List<String>> linhas() {
        return vendas.stream()
                .map(v -> List.of(v.produto(), String.valueOf(v.quantidade()), v.total().toPlainString()))
                .toList();
    }

    @Override
    protected String rodape() {
        BigDecimal total = vendas.stream().map(Venda::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        return "Total geral: " + total.toPlainString();
    }
}
