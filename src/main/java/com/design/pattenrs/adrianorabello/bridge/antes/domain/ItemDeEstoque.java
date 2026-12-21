package com.design.pattenrs.adrianorabello.bridge.antes.domain;

public record ItemDeEstoque(String produto, int quantidade, int minimo) {

    public boolean precisaRepor() {
        return quantidade < minimo;
    }
}
