package com.design.pattenrs.adrianorabello.bridge.depois;

import com.design.pattenrs.adrianorabello.bridge.depois.domain.ItemDeEstoque;
import com.design.pattenrs.adrianorabello.bridge.depois.domain.Venda;
import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoCsv;
import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoDeRelatorio;
import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoHtml;
import com.design.pattenrs.adrianorabello.bridge.depois.formato.FormatoMarkdown;
import com.design.pattenrs.adrianorabello.bridge.depois.relatorio.Relatorio;
import com.design.pattenrs.adrianorabello.bridge.depois.relatorio.RelatorioDeEstoque;
import com.design.pattenrs.adrianorabello.bridge.depois.relatorio.RelatorioDeVendas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Bridge (depois): relatórios gerenciais")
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
            assertThat(new RelatorioDeVendas(vendas, new FormatoCsv()).gerar()).isEqualTo("# Relatório de Vendas\nProduto;Quantidade;Total\nCaneta;10;25.00\nCaderno;5;50.00\n# Total geral: 75.00");
        }

        @Test
        @DisplayName("vendas em Markdown")
        void vendasMarkdown() {
            assertThat(new RelatorioDeVendas(vendas, new FormatoMarkdown()).gerar()).isEqualTo("## Relatório de Vendas\n| Produto | Quantidade | Total |\n|---|---|---|\n| Caneta | 10 | 25.00 |\n| Caderno | 5 | 50.00 |\n**Total geral: 75.00**");
        }

        @Test
        @DisplayName("estoque em CSV")
        void estoqueCsv() {
            assertThat(new RelatorioDeEstoque(estoque, new FormatoCsv()).gerar()).isEqualTo("# Relatório de Estoque\nProduto;Quantidade;Situação\nCaneta;100;OK\nCaderno;8;REPOR\n# Itens para repor: 1");
        }

        @Test
        @DisplayName("estoque em Markdown")
        void estoqueMarkdown() {
            assertThat(new RelatorioDeEstoque(estoque, new FormatoMarkdown()).gerar()).isEqualTo("## Relatório de Estoque\n| Produto | Quantidade | Situação |\n|---|---|---|\n| Caneta | 100 | OK |\n| Caderno | 8 | REPOR |\n**Itens para repor: 1**");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("relatório sem dados é rejeitado")
        void semDados() {
            assertThatThrownBy(() -> new RelatorioDeVendas(List.of(), new FormatoCsv()).gerar())
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Nova demanda: HTML")
    class NovaDemanda {

        @Test
        @DisplayName("uma única classe de formato serve para vendas e estoque")
        void html() {
            assertThat(new RelatorioDeVendas(vendas, new FormatoHtml()).gerar()).isEqualTo(
                    "<h2>Relatório de Vendas</h2>\n<table>\n<tr><th>Produto</th><th>Quantidade</th><th>Total</th></tr>\n"
                            + "<tr><td>Caneta</td><td>10</td><td>25.00</td></tr>\n"
                            + "<tr><td>Caderno</td><td>5</td><td>50.00</td></tr>\n"
                            + "</table>\n<p>Total geral: 75.00</p>");
            assertThat(new RelatorioDeEstoque(estoque, new FormatoHtml()).gerar())
                    .startsWith("<h2>Relatório de Estoque</h2>")
                    .contains("<tr><td>Caderno</td><td>8</td><td>REPOR</td></tr>");
        }
    }

    @Nested
    @DisplayName("Benefícios do Bridge")
    class Beneficios {

        @Test
        @DisplayName("o mesmo tipo de relatório roda com qualquer formato, escolhido em tempo de execução")
        void formatoEmRuntime() {
            for (FormatoDeRelatorio formato : List.of(new FormatoCsv(), new FormatoMarkdown(), new FormatoHtml())) {
                Relatorio relatorio = new RelatorioDeVendas(vendas, formato);
                assertThat(relatorio.gerar()).contains("Relatório de Vendas").contains("75.00");
            }
        }

        @Test
        @DisplayName("um formato fake prova que a abstração só usa as operações primitivas")
        void formatoFake() {
            FormatoDeRelatorio contador = new FormatoDeRelatorio() {
                public String titulo(String t) { return "T"; }
                public String cabecalho(List<String> c) { return "C" + c.size(); }
                public String linha(List<String> v) { return "L"; }
                public String rodape(String r) { return "R"; }
            };

            assertThat(new RelatorioDeEstoque(estoque, contador).gerar()).isEqualTo("T\nC3\nL\nL\nR");
        }
    }
}
