package com.design.pattenrs.adrianorabello.visitor.antes.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Versão "sem padrão": cada análise percorre os ativos com uma cadeia de instanceof.
 */
public class Carteira {

    private final List<Ativo> ativos = new ArrayList<>();

    public Carteira adicionar(Ativo ativo) {
        ativos.add(ativo);
        return this;
    }

    public BigDecimal valorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Ativo ativo : ativos) {
            total = total.add(valorDeMercado(ativo));
        }
        return total;
    }

    // DOR: cadeia de instanceof nº 1
    private BigDecimal valorDeMercado(Ativo ativo) {
        if (ativo instanceof Acao acao) {
            return dinheiro(acao.precoAtual().multiply(BigDecimal.valueOf(acao.quantidade())));
        } else if (ativo instanceof Cdb cdb) {
            return dinheiro(cdb.valorAplicado());
        } else if (ativo instanceof FundoImobiliario fii) {
            return dinheiro(fii.precoDaCota().multiply(BigDecimal.valueOf(fii.cotas())));
        }
        throw new IllegalArgumentException("Ativo desconhecido: " + ativo);
    }

    // DOR: cadeia de instanceof nº 2, mesma estrutura
    public BigDecimal rendimentoAnualEstimado() {
        BigDecimal total = BigDecimal.ZERO;
        for (Ativo ativo : ativos) {
            BigDecimal rendimento;
            if (ativo instanceof Acao acao) {
                rendimento = valorDeMercado(acao).multiply(acao.dividendYieldAnual());
            } else if (ativo instanceof Cdb cdb) {
                rendimento = cdb.valorAplicado().multiply(cdb.taxaAnual());
            } else if (ativo instanceof FundoImobiliario fii) {
                rendimento = fii.rendimentoMensalPorCota().multiply(BigDecimal.valueOf(fii.cotas() * 12L));
            } else {
                throw new IllegalArgumentException("Ativo desconhecido: " + ativo);
            }
            total = total.add(dinheiro(rendimento));
        }
        return total;
    }

    // DOR: cadeia de instanceof nº 3. A "exposição por risco" seria a nº 4...
    public List<String> extrato() {
        List<String> linhas = new ArrayList<>();
        for (Ativo ativo : ativos) {
            if (ativo instanceof Acao acao) {
                linhas.add("Ação " + acao.ticker() + ": " + acao.quantidade() + " x R$ " + dinheiro(acao.precoAtual())
                        + " = R$ " + valorDeMercado(acao));
            } else if (ativo instanceof Cdb cdb) {
                linhas.add("CDB " + cdb.banco() + ": aplicado R$ " + dinheiro(cdb.valorAplicado()) + " a "
                        + cdb.taxaAnual().movePointRight(2).stripTrailingZeros().toPlainString() + "% a.a.");
            } else if (ativo instanceof FundoImobiliario fii) {
                linhas.add("FII " + fii.ticker() + ": " + fii.cotas() + " cotas x R$ " + dinheiro(fii.precoDaCota())
                        + " = R$ " + valorDeMercado(fii));
            } else {
                throw new IllegalArgumentException("Ativo desconhecido: " + ativo);
            }
        }
        return linhas;
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_EVEN);
    }
}
