package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.mexico;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteProduct (moeda do México). */
public class FormatadorPesoMexicano implements FormatadorDeMoeda {

    @Override
    public String formatar(BigDecimal valor) {
        return "$" + FormatadorDeMoeda.numero(valor, ',', '.') + " MXN";
    }
}
