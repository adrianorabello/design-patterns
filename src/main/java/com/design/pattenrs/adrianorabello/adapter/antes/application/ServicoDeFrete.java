package com.design.pattenrs.adrianorabello.adapter.antes.application;

import com.design.pattenrs.adrianorabello.adapter.antes.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.antes.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.antes.infra.correios.CorreiosWebService;
import com.design.pattenrs.adrianorabello.adapter.antes.infra.loggi.LoggiClient;
import com.design.pattenrs.adrianorabello.adapter.antes.infra.loggi.LoggiQuote;
import com.design.pattenrs.adrianorabello.adapter.antes.infra.loggi.LoggiRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Versão "sem padrão": o serviço de checkout fala diretamente a língua de cada SDK.
 */
public class ServicoDeFrete {

    // DOR: dependência direta das classes concretas dos fornecedores.
    private final CorreiosWebService correios;
    private final LoggiClient loggi;

    public ServicoDeFrete(CorreiosWebService correios, LoggiClient loggi) {
        this.correios = correios;
        this.loggi = loggi;
    }

    public List<CotacaoDeFrete> cotar(Remessa remessa) {
        List<CotacaoDeFrete> cotacoes = new ArrayList<>();

        // ---- Correios: CEP como int, peso em gramas, resposta em texto com centavos ----
        int cepOrigem = Integer.parseInt(remessa.cepOrigem().replace("-", ""));
        int cepDestino = Integer.parseInt(remessa.cepDestino().replace("-", ""));
        int gramas = remessa.pesoKg().multiply(BigDecimal.valueOf(1000)).intValue();
        String resposta = correios.calcPrecoPrazo(cepOrigem, cepDestino, gramas);
        Map<String, String> campos = new HashMap<>();
        for (String par : resposta.split(";")) {
            String[] chaveValor = par.split("=");
            campos.put(chaveValor[0], chaveValor[1]);
        }
        BigDecimal valorCorreios = new BigDecimal(campos.get("precoCentavos")).movePointLeft(2);
        cotacoes.add(new CotacaoDeFrete("Correios", valorCorreios, Integer.parseInt(campos.get("prazo"))));

        // ---- Loggi: CEP sem hífen, peso double, preço double e prazo em horas ----
        // DOR: mais um bloco de conversão. A próxima transportadora vai entrar aqui embaixo.
        LoggiQuote quote = loggi.quote(new LoggiRequest(
                remessa.cepOrigem().replace("-", ""),
                remessa.cepDestino().replace("-", ""),
                remessa.pesoKg().doubleValue()));
        BigDecimal valorLoggi = BigDecimal.valueOf(quote.priceInReais()).setScale(2, RoundingMode.HALF_EVEN);
        int diasLoggi = (int) Math.ceil(quote.deliveryHours() / 24.0);
        cotacoes.add(new CotacaoDeFrete("Loggi", valorLoggi, diasLoggi));

        return cotacoes;
    }

    public CotacaoDeFrete maisBarata(Remessa remessa) {
        return cotar(remessa).stream()
                .min(Comparator.comparing(CotacaoDeFrete::valor))
                .orElseThrow();
    }
}
