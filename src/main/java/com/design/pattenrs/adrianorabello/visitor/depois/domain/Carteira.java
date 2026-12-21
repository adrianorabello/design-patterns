package com.design.pattenrs.adrianorabello.visitor.depois.domain;

import com.design.pattenrs.adrianorabello.visitor.depois.visitante.CalculoDeRendimentoAnual;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.CalculoDeValorDeMercado;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.ClassificacaoDeRisco;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.GeradorDeExtrato;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.Risco;
import com.design.pattenrs.adrianorabello.visitor.depois.visitante.VisitanteDeAtivo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Papel no padrão: ObjectStructure.
 * Percorre os elementos aplicando um visitante. Não tem nenhum instanceof.
 */
public class Carteira {

    private final List<Ativo> ativos = new ArrayList<>();

    public Carteira adicionar(Ativo ativo) {
        ativos.add(ativo);
        return this;
    }

    /** Aplica QUALQUER visitante a todos os ativos. É o ponto de extensão para análises futuras. */
    public <R> List<R> aplicar(VisitanteDeAtivo<R> visitante) {
        return ativos.stream().map(ativo -> ativo.aceitar(visitante)).toList();
    }

    public BigDecimal valorTotal() {
        return somar(aplicar(new CalculoDeValorDeMercado()));
    }

    public BigDecimal rendimentoAnualEstimado() {
        return somar(aplicar(new CalculoDeRendimentoAnual()));
    }

    public List<String> extrato() {
        return aplicar(new GeradorDeExtrato());
    }

    /** NOVA DEMANDA: combina dois visitantes (risco + valor de mercado) sem tocar nos ativos. */
    public Map<Risco, BigDecimal> exposicaoPorRisco() {
        ClassificacaoDeRisco classificacao = new ClassificacaoDeRisco();
        CalculoDeValorDeMercado valorDeMercado = new CalculoDeValorDeMercado();
        Map<Risco, BigDecimal> exposicao = new EnumMap<>(Risco.class);
        for (Ativo ativo : ativos) {
            exposicao.merge(ativo.aceitar(classificacao), ativo.aceitar(valorDeMercado), BigDecimal::add);
        }
        return exposicao;
    }

    private static BigDecimal somar(List<BigDecimal> valores) {
        return valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
