package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica;

/**
 * Papel no padrão: AbstractFactory.
 * Declara um método de criação para cada produto da família.
 * Quem recebe uma FabricaFiscal tem a garantia de que os três produtos são do MESMO país.
 */
public interface FabricaFiscal {

    CalculadoraDeImposto criarCalculadoraDeImposto();

    FormatadorDeMoeda criarFormatadorDeMoeda();

    ModeloDeDocumento criarModeloDeDocumento();
}
