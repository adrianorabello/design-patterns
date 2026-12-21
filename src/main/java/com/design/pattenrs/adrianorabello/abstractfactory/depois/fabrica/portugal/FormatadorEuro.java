package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.portugal;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;

import java.math.BigDecimal;

/** Papel no padrão: ConcreteProduct (moeda de Portugal). */
public class FormatadorEuro implements FormatadorDeMoeda {

    @Override
    public String formatar(BigDecimal valor) {
        return FormatadorDeMoeda.numero(valor, '.', ',') + " €";
    }
}
