package com.design.pattenrs.adrianorabello.builder.depois.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Papel no padrão: Product.
 * Imutável e com construtor privado: a ÚNICA forma de criar uma Apolice é pelo Builder.
 */
public final class Apolice {

    private final String segurado;
    private final String placa;
    private final BigDecimal valorDoVeiculo;
    private final boolean colisao;
    private final boolean roubo;
    private final BigDecimal limiteTerceiros;
    private final int diasCarroReserva;
    private final boolean assistencia24h;
    private final boolean vidros;
    private final int classeDeBonus;

    // Construtor privado recebe o Builder já preenchido e validado.
    private Apolice(Builder builder) {
        this.segurado = builder.segurado;
        this.placa = builder.placa;
        this.valorDoVeiculo = builder.valorDoVeiculo;
        this.colisao = builder.colisao;
        this.roubo = builder.roubo;
        this.limiteTerceiros = builder.limiteTerceiros;
        this.diasCarroReserva = builder.diasCarroReserva;
        this.assistencia24h = builder.assistencia24h;
        this.vidros = builder.vidros;
        this.classeDeBonus = builder.classeDeBonus;
    }

    /** Ponto de entrada do Builder: os obrigatórios vão aqui, os opcionais em métodos com nome. */
    public static Builder builder(String segurado, String placa, BigDecimal valorDoVeiculo) {
        return new Builder(segurado, placa, valorDoVeiculo);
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
        if (vidros) {
            subtotal = subtotal.add(new BigDecimal("250.00"));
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
    public boolean vidros() { return vidros; }
    public int classeDeBonus() { return classeDeBonus; }

    /**
     * Papel no padrão: Builder (ConcreteBuilder).
     * Guarda o estado parcial e expõe um método com NOME para cada opção.
     */
    public static final class Builder {

        // Obrigatórios: chegam pelo construtor do Builder.
        private final String segurado;
        private final String placa;
        private final BigDecimal valorDoVeiculo;

        // Opcionais: já nascem com valores padrão, então quem não quer não precisa passar false/null.
        private boolean colisao;
        private boolean roubo;
        private BigDecimal limiteTerceiros;
        private int diasCarroReserva;
        private boolean assistencia24h;
        private boolean vidros;
        private int classeDeBonus;

        private Builder(String segurado, String placa, BigDecimal valorDoVeiculo) {
            this.segurado = segurado;
            this.placa = placa;
            this.valorDoVeiculo = valorDoVeiculo;
        }

        // Cada passo devolve o próprio Builder, o que permite a interface fluente.
        public Builder comColisao() {
            this.colisao = true;
            return this;
        }

        public Builder comRoubo() {
            this.roubo = true;
            return this;
        }

        public Builder comTerceiros(BigDecimal limite) {
            this.limiteTerceiros = Objects.requireNonNull(limite, "Limite de terceiros é obrigatório");
            return this;
        }

        public Builder comCarroReserva(int dias) {
            this.diasCarroReserva = dias;
            return this;
        }

        public Builder comAssistencia24h() {
            this.assistencia24h = true;
            return this;
        }

        /** NOVA DEMANDA: cobertura de vidros. Um método novo, e nenhuma chamada existente quebra. */
        public Builder comVidros() {
            this.vidros = true;
            return this;
        }

        public Builder comClasseDeBonus(int classe) {
            this.classeDeBonus = classe;
            return this;
        }

        /** Último passo: valida o conjunto inteiro (regras entre campos) e só então cria o Product. */
        public Apolice build() {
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
            return new Apolice(this);
        }
    }
}
