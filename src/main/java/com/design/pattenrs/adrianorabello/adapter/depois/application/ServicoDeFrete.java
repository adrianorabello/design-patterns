package com.design.pattenrs.adrianorabello.adapter.depois.application;

import com.design.pattenrs.adrianorabello.adapter.depois.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Transportadora;

import java.util.Comparator;
import java.util.List;

/**
 * Papel no padrão: Client.
 * Trabalha só com o Target (Transportadora). Não importa nada de infra: nenhum SDK, nenhuma conversão.
 */
public class ServicoDeFrete {

    private final List<Transportadora> transportadoras;

    public ServicoDeFrete(List<Transportadora> transportadoras) {
        this.transportadoras = List.copyOf(transportadoras);
    }

    public List<CotacaoDeFrete> cotar(Remessa remessa) {
        // Todas as transportadoras "falam" a mesma língua graças aos adapters.
        return transportadoras.stream()
                .map(transportadora -> transportadora.cotar(remessa))
                .toList();
    }

    public CotacaoDeFrete maisBarata(Remessa remessa) {
        return cotar(remessa).stream()
                .min(Comparator.comparing(CotacaoDeFrete::valor))
                .orElseThrow(() -> new IllegalStateException("Nenhuma transportadora configurada"));
    }
}
