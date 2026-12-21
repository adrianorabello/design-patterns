package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.portugal;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FabricaFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

/** Papel no padrão: ConcreteFactory (família Portugal). */
public class FabricaFiscalPortugal implements FabricaFiscal {

    @Override
    public CalculadoraDeImposto criarCalculadoraDeImposto() {
        return new CalculadoraIvaPortugal();
    }

    @Override
    public FormatadorDeMoeda criarFormatadorDeMoeda() {
        return new FormatadorEuro();
    }

    @Override
    public ModeloDeDocumento criarModeloDeDocumento() {
        return new ModeloFatura();
    }
}
