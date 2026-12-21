package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica;

/** Papel no padrão: AbstractProduct (produto C da família fiscal). */
public interface ModeloDeDocumento {

    String tipo();

    default String montar(String cliente, String valor, String rotuloDoImposto, String imposto, String total) {
        return tipo() + " | Cliente: " + cliente
                + " | Valor: " + valor
                + " | " + rotuloDoImposto + ": " + imposto
                + " | Total: " + total;
    }
}
