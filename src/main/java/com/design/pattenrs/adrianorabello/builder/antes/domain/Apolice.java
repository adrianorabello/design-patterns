package com.design.pattenrs.adrianorabello.builder.antes.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Versão "sem padrão": construtores telescópicos.
 * Cada cobertura nova empurra mais um parâmetro posicional para o fim da lista.
 */
public class Apolice {

    private final String segurado;
    private final String placa;
    private final BigDecimal valorDoVeiculo;
    private final boolean colisao;
    private final boolean roubo;
    private final BigDecimal limiteTerceiros;
    private final int diasCarroReserva;
    private final boolean assistencia24h;
    private final int classeDeBonus;

    // DOR: 4 construtores encadeados. Qual deles chamar? Que valor passar para "não quero"?
    public Apolice(String segurado, String placa, BigDecimal valorDoVeiculo) {
        this(segurado, placa, valorDoVeiculo, false, false);
    }

    public Apolice(String segurado, String placa, BigDecimal valorDoVeiculo, boolean colisao, boolean roubo) {
        this(segurado, placa, valorDoVeiculo, colisao, roubo, null);
    }

    public Apolice(String segurado, String placa, BigDecimal valorDoVeiculo, boolean colisao, boolean roubo,
                   BigDecimal limiteTerceiros) {
        this(segurado, placa, valorDoVeiculo, colisao, roubo, limiteTerceiros, 0, false, 0);
    }

    // DOR: 9 parâmetros, 3 boolean. Trocar "colisao" por "roubo" compila sem nenhum aviso.
    public Apolice(String segurado, String placa, BigDecimal valorDoVeiculo, boolean colisao, boolean roubo,
                   BigDecimal limiteTerceiros, int diasCarroReserva, boolean assistencia24h, int classeDeBonus) {
        if (segurado == null || segurado.isBlank()) {
            throw new IllegalArgumentException("Segurado é obrigatório");
        }
        if (placa == null || placa.isBlank()) {
            throw new IllegalArgumentException("Placa é obrigatória");
        }
        if (valorDoVeiculo == null || valorDoVeiculo.signum() <= 0) {
            throw new IllegalArgumentException("Valor do veículo deve ser maior que zero");
        }
        if (diasCarroReserva < 0 || diasCarroReserva > 30) {
            throw new IllegalArgumentException("Carro reserva deve ter entre 0 e 30 dias");
        }
        if (diasCarroReserva > 0 && !colisao && !roubo) {
            throw new IllegalArgumentException("Carro reserva exige cobertura de colisão ou roubo");
        }
        if (classeDeBonus < 0 || classeDeBonus > 10) {
            throw new IllegalArgumentException("Classe de bônus deve estar entre 0 e 10");
        }
        this.segurado = segurado;
        this.placa = placa;
        this.valorDoVeiculo = valorDoVeiculo;
        this.colisao = colisao;
        this.roubo = roubo;
        this.limiteTerceiros = limiteTerceiros;
        this.diasCarroReserva = diasCarroReserva;
        this.assistencia24h = assistencia24h;
        this.classeDeBonus = classeDeBonus;
    }

    public BigDecimal premioAnual() {
        BigDecimal subtotal = valorDoVeiculo.multiply(new BigDecimal("0.02"));
        if (colisao) {
            subtotal = subtotal.add(valorDoVeiculo.multiply(new BigDecimal("0.015")));
        }
        if (roubo) {
            subtotal = subtotal.add(valorDoVeiculo.multiply(new BigDecimal("0.01")));
        }
        if (limiteTerceiros != null) {
            subtotal = subtotal.add(limiteTerceiros.multiply(new BigDecimal("0.005")));
        }
        subtotal = subtotal.add(new BigDecimal("15.00").multiply(BigDecimal.valueOf(diasCarroReserva)));
        if (assistencia24h) {
            subtotal = subtotal.add(new BigDecimal("120.00"));
        }
        BigDecimal desconto = subtotal.multiply(new BigDecimal("0.03").multiply(BigDecimal.valueOf(classeDeBonus)));
        return subtotal.subtract(desconto).setScale(2, RoundingMode.HALF_EVEN);
    }

    public String segurado() { return segurado; }
    public String placa() { return placa; }
    public BigDecimal valorDoVeiculo() { return valorDoVeiculo; }
    public boolean colisao() { return colisao; }
    public boolean roubo() { return roubo; }
    public BigDecimal limiteTerceiros() { return limiteTerceiros; }
    public int diasCarroReserva() { return diasCarroReserva; }
    public boolean assistencia24h() { return assistencia24h; }
    public int classeDeBonus() { return classeDeBonus; }
}
