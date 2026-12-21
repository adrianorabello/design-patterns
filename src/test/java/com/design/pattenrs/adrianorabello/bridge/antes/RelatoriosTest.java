package com.design.pattenrs.adrianorabello.bridge.antes;

import com.design.pattenrs.adrianorabello.bridge.antes.domain.ItemDeEstoque;
import com.design.pattenrs.adrianorabello.bridge.antes.domain.Venda;
import com.design.pattenrs.adrianorabello.bridge.antes.relatorio.RelatorioDeEstoqueCsv;
import com.design.pattenrs.adrianorabello.bridge.antes.relatorio.RelatorioDeEstoqueMarkdown;
import com.design.pattenrs.adrianorabello.bridge.antes.relatorio.RelatorioDeVendasCsv;
import com.design.pattenrs.adrianorabello.bridge.antes.relatorio.RelatorioDeVendasMarkdown;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Bridge (antes): relatórios gerenciais")
class RelatoriosTest {

    private final List<Venda> vendas = List.of(
            new Venda("Caneta", 10, new BigDecimal("2.50")),
            new Venda("Caderno", 5, new BigDecimal("10.00")));

    private final List<ItemDeEstoque> estoque = List.of(
            new ItemDeEstoque("Caneta", 100, 50),
            new ItemDeEstoque("Caderno", 8, 20));

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("vendas em CSV")
        void vendasCsv() {
            assertThat(new RelatorioDeVendasCsv(vendas).gerar()).isEqualTo("# Relatório de Vendas\nProduto;Quantidade;Total\nCaneta;10;25.00\nCaderno;5;50.00\n# Total geral: 75.00");
        }

        @Test
        @DisplayName("vendas em Markdown")
        void vendasMarkdown() {
            assertThat(new RelatorioDeVendasMarkdown(vendas).gerar()).isEqualTo("## Relatório de Vendas\n| Produto | Quantidade | Total |\n|---|---|---|\n| Caneta | 10 | 25.00 |\n| Caderno | 5 | 50.00 |\n**Total geral: 75.00**");
        }

        @Test
        @DisplayName("estoque em CSV")
        void estoqueCsv() {
            assertThat(new RelatorioDeEstoqueCsv(estoque).gerar()).isEqualTo("# Relatório de Estoque\nProduto;Quantidade;Situação\nCaneta;100;OK\nCaderno;8;REPOR\n# Itens para repor: 1");
        }

        @Test
        @DisplayName("estoque em Markdown")
        void estoqueMarkdown() {
            assertThat(new RelatorioDeEstoqueMarkdown(estoque).gerar()).isEqualTo("## Relatório de Estoque\n| Produto | Quantidade | Situação |\n|---|---|---|\n| Caneta | 100 | OK |\n| Caderno | 8 | REPOR |\n**Itens para repor: 1**");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("relatório sem dados é rejeitado")
        void semDados() {
            assertThatThrownBy(() -> new RelatorioDeVendasCsv(List.of()).gerar())
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

}
