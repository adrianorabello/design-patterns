package com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.domain.Pais;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.brasil.FabricaFiscalBrasil;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.mexico.FabricaFiscalMexico;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.portugal.FabricaFiscalPortugal;

/**
 * Ponto ÚNICO que traduz um país na sua fábrica concreta (composition root).
 * No antes havia três switch espalhados pelo serviço; agora há um só, que só escolhe a família.
 */
public final class FabricasFiscais {

    private FabricasFiscais() {
    }

    public static FabricaFiscal para(Pais pais) {
        if (pais == null) {
            throw new IllegalArgumentException("País é obrigatório");
        }
        return switch (pais) {
            case BRASIL -> new FabricaFiscalBrasil();
            case PORTUGAL -> new FabricaFiscalPortugal();
            case MEXICO -> new FabricaFiscalMexico();
        };
    }
}
