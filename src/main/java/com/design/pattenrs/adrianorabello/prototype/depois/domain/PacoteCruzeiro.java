package com.design.pattenrs.adrianorabello.prototype.depois.domain;

import java.math.BigDecimal;

/** Papel no padrão: ConcretePrototype. */
public class PacoteCruzeiro extends PacoteDeViagem {

    private static final BigDecimal TAXA_PORTUARIA = new BigDecimal("300.00");

    private final String cabine;

    public PacoteCruzeiro(String nome, String destino, int noites, BigDecimal diaria, Hospedagem hospedagem,
                          String cabine) {
        super(nome, destino, noites, diaria, hospedagem);
        this.cabine = cabine;
    }

    // Copia o que é seu e delega o resto para a superclasse.
    protected PacoteCruzeiro(PacoteCruzeiro origem) {
        super(origem);
        this.cabine = origem.cabine;
    }

    // Retorno covariante: quem clona um cruzeiro recebe um cruzeiro, sem instanceof.
    @Override
    public PacoteCruzeiro clonar() {
        return new PacoteCruzeiro(this);
    }

    @Override
    public BigDecimal precoTotal() {
        return super.precoTotal().add(TAXA_PORTUARIA);
    }

    public String cabine() { return cabine; }
}
