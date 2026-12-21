package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.mexico;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FabricaFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

/**
 * Papel no padrão: ConcreteFactory (família México).
 * NOVA DEMANDA: um país novo é só uma família nova. O ServicoDeFaturamento não foi alterado.
 */
public class FabricaFiscalMexico implements FabricaFiscal {

    @Override
    public CalculadoraDeImposto criarCalculadoraDeImposto() {
        return new CalculadoraIvaMexico();
    }

    @Override
    public FormatadorDeMoeda criarFormatadorDeMoeda() {
        return new FormatadorPesoMexicano();
    }

    @Override
    public ModeloDeDocumento criarModeloDeDocumento() {
        return new ModeloCfdi();
    }
}
