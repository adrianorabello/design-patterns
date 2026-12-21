package com.design.pattenrs.adrianorabello.adapter.depois.adapter;

import com.design.pattenrs.adrianorabello.adapter.depois.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Transportadora;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.correios.CorreiosWebService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Papel no padrão: Adapter (Object Adapter).
 * Implementa o Target (Transportadora) e delega para o Adaptee (CorreiosWebService),
 * traduzindo a ida (Remessa para int/gramas) e a volta (String/centavos para CotacaoDeFrete).
 */
public class CorreiosAdapter implements Transportadora {

    // O Adaptee é recebido por composição: o adapter "embrulha" o SDK.
    private final CorreiosWebService correios;

    public CorreiosAdapter(CorreiosWebService correios) {
        this.correios = correios;
    }

    @Override
    public String nome() {
        return "Correios";
    }

    @Override
    public CotacaoDeFrete cotar(Remessa remessa) {
        // 1) Traduz a requisição do nosso formato para o formato do Adaptee.
        int cepOrigem = Integer.parseInt(remessa.cepOrigem().replace("-", ""));
        int cepDestino = Integer.parseInt(remessa.cepDestino().replace("-", ""));
        int gramas = remessa.pesoKg().multiply(BigDecimal.valueOf(1000)).intValue();

        // 2) Chama o Adaptee exatamente como ele exige.
        String resposta = correios.calcPrecoPrazo(cepOrigem, cepDestino, gramas);

        // 3) Traduz a resposta de volta para o formato do Target.
        Map<String, String> campos = new HashMap<>();
        for (String par : resposta.split(";")) {
            String[] chaveValor = par.split("=");
            campos.put(chaveValor[0], chaveValor[1]);
        }
        BigDecimal valor = new BigDecimal(campos.get("precoCentavos")).movePointLeft(2);
        return new CotacaoDeFrete(nome(), valor, Integer.parseInt(campos.get("prazo")));
    }
}
