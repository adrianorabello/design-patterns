package com.design.pattenrs.adrianorabello.adapter.depois.infra.loggi;

/** Simula o SDK moderno da Loggi (código de terceiro, NÃO podemos alterar). */
public class LoggiClient {

    public LoggiQuote quote(LoggiRequest request) {
        double price = 12.0 + 4.5 * request.weightKg();
        boolean sameRegion = request.originZip().charAt(0) == request.destinationZip().charAt(0);
        return new LoggiQuote(price, sameRegion ? 48 : 96);
    }
}
