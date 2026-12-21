package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.brasil;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteProduct (moeda do Brasil). */
public class FormatadorReal implements FormatadorDeMoeda {

    @Override
    public String formatar(BigDecimal valor) {
        return "R$ " + FormatadorDeMoeda.numero(valor, '.', ',');
    }
}
