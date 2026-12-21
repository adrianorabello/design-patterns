package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.portugal;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

/** Papel no padrão: ConcreteProduct (documento fiscal de Portugal). */
public class ModeloFatura implements ModeloDeDocumento {

    @Override
    public String tipo() {
        return "Fatura";
    }
}
