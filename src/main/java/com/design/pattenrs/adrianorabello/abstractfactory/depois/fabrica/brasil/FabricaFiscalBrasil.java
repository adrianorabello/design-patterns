package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.brasil;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FabricaFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

/** Papel no padrão: ConcreteFactory (família Brasil). */
public class FabricaFiscalBrasil implements FabricaFiscal {

    @Override
    public CalculadoraDeImposto criarCalculadoraDeImposto() {
        return new CalculadoraIcms();      // produto A da família Brasil
    }

    @Override
    public FormatadorDeMoeda criarFormatadorDeMoeda() {
        return new FormatadorReal();       // produto B da família Brasil
    }

    @Override
    public ModeloDeDocumento criarModeloDeDocumento() {
        return new ModeloNfe();            // produto C da família Brasil
    }
}
