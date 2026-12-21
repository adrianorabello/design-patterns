package com.design.pattenrs.adrianorabello.prototype.antes.domain;

import java.math.BigDecimal;

public class PacoteCruzeiro extends PacoteDeViagem {

    private static final BigDecimal TAXA_PORTUARIA = new BigDecimal("300.00");

    private String cabine;

    public PacoteCruzeiro() {
    }

    public PacoteCruzeiro(String nome, String destino, int noites, BigDecimal diaria, Hospedagem hospedagem,
                          String cabine) {
        super(nome, destino, noites, diaria, hospedagem);
        this.cabine = cabine;
    }

    @Override
    public BigDecimal precoTotal() {
        return super.precoTotal().add(TAXA_PORTUARIA);
    }

    public String getCabine() { return cabine; }
    public void setCabine(String cabine) { this.cabine = cabine; }
}
