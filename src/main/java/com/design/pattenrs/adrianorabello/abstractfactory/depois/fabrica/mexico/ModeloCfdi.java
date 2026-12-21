package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.mexico;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

/** Papel no padrão: ConcreteProduct (documento fiscal do México). */
public class ModeloCfdi implements ModeloDeDocumento {

    @Override
    public String tipo() {
        return "CFDI";
    }
}
