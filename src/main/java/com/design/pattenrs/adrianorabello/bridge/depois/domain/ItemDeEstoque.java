package com.design.pattenrs.adrianorabello.bridge.depois.domain;

public record ItemDeEstoque(String produto, int quantidade, int minimo) {

    public boolean precisaRepor() {
        return quantidade < minimo;
    }
}
