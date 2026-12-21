package com.design.pattenrs.adrianorabello.bridge.antes.relatorio;

import com.design.pattenrs.adrianorabello.bridge.antes.domain.Venda;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tipo "Vendas". O formato fica nas subclasses, então cada formato novo
 * precisa de uma subclasse AQUI e outra em RelatorioDeEstoque.
 */
public abstract class RelatorioDeVendas {

    protected final List<Venda> vendas;

    protected RelatorioDeVendas(List<Venda> vendas) {
        if (vendas == null || vendas.isEmpty()) {
            throw new IllegalArgumentException("Relatório sem dados");
        }
        this.vendas = List.copyOf(vendas);
    }

    protected BigDecimal totalGeral() {
        return vendas.stream().map(Venda::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public abstract String gerar();
}
