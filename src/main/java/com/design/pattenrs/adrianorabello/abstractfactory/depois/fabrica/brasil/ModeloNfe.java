package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.brasil;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

/** Papel no padrão: ConcreteProduct (documento fiscal do Brasil). */
public class ModeloNfe implements ModeloDeDocumento {

    @Override
    public String tipo() {
        return "NF-e";
    }
}
