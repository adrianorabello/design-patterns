package com.design.pattenrs.adrianorabello.adapter.depois.adapter;

import com.design.pattenrs.adrianorabello.adapter.depois.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Transportadora;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.transrapida.RespostaTransRapida;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.transrapida.TransRapidaApi;

import java.math.BigDecimal;

/**
 * Papel no padrão: Adapter.
 * NOVA DEMANDA: transportadora nova = adapter novo. ServicoDeFrete não foi tocado.
 */
public class TransRapidaAdapter implements Transportadora {

    private final TransRapidaApi api;

    public TransRapidaAdapter(TransRapidaApi api) {
        this.api = api;
    }

    @Override
    public String nome() {
        return "TransRápida";
    }

    @Override
    public CotacaoDeFrete cotar(Remessa remessa) {
        long gramas = remessa.pesoKg().multiply(BigDecimal.valueOf(1000)).longValue();
        RespostaTransRapida resposta = api.cotacao(remessa.cepDestino().replace("-", ""), gramas);
        return new CotacaoDeFrete(nome(), new BigDecimal(resposta.valor()), resposta.diasUteis());
    }
}
