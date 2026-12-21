package com.design.pattenrs.adrianorabello.adapter.depois.adapter;

import com.design.pattenrs.adrianorabello.adapter.depois.domain.CotacaoDeFrete;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Remessa;
import com.design.pattenrs.adrianorabello.adapter.depois.domain.Transportadora;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.loggi.LoggiClient;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.loggi.LoggiQuote;
import com.design.pattenrs.adrianorabello.adapter.depois.infra.loggi.LoggiRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Papel no padrão: Adapter. Traduz Remessa ↔ LoggiRequest/LoggiQuote (double, horas). */
public class LoggiAdapter implements Transportadora {

    private final LoggiClient loggi;

    public LoggiAdapter(LoggiClient loggi) {
        this.loggi = loggi;
    }

    @Override
    public String nome() {
        return "Loggi";
    }

    @Override
    public CotacaoDeFrete cotar(Remessa remessa) {
        // Ida: nosso domínio → formato da Loggi.
        LoggiQuote quote = loggi.quote(new LoggiRequest(
                remessa.cepOrigem().replace("-", ""),
                remessa.cepDestino().replace("-", ""),
                remessa.pesoKg().doubleValue()));

        // Volta: double → BigDecimal e horas → dias (arredondando para cima).
        BigDecimal valor = BigDecimal.valueOf(quote.priceInReais()).setScale(2, RoundingMode.HALF_EVEN);
        int dias = (int) Math.ceil(quote.deliveryHours() / 24.0);
        return new CotacaoDeFrete(nome(), valor, dias);
    }
}
