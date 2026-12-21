package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Papel no padrão: AbstractProduct (produto B da família fiscal). */
public interface FormatadorDeMoeda {

    String formatar(BigDecimal valor);

    /** Utilitário compartilhado pelos produtos concretos. */
    static String numero(BigDecimal valor, char separadorDeMilhar, char separadorDecimal) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator(separadorDeMilhar);
        simbolos.setDecimalSeparator(separadorDecimal);
        return new DecimalFormat("#,##0.00", simbolos).format(valor);
    }
}
