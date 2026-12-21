package com.design.pattenrs.adrianorabello.adapter.depois.infra.transrapida;

import java.math.BigDecimal;

/** Simula a API da TransRápida (código de terceiro, NÃO podemos alterar). */
public class TransRapidaApi {

    public RespostaTransRapida cotacao(String cepDestinoSemHifen, long pesoEmGramas) {
        BigDecimal valor = new BigDecimal("10.00").add(new BigDecimal("0.004").multiply(BigDecimal.valueOf(pesoEmGramas)));
        return new RespostaTransRapida(valor.setScale(2).toPlainString(), 3);
    }
}
