package com.design.pattenrs.adrianorabello.chainofresponsibility.depois.domain;

public record Decisao(Status status, String responsavel, String motivo) {

    public static Decisao aprovado(String responsavel) {
        return new Decisao(Status.APROVADO, responsavel, "Dentro da alçada");
    }

    public static Decisao rejeitado(String responsavel, String motivo) {
        return new Decisao(Status.REJEITADO, responsavel, motivo);
    }
}
