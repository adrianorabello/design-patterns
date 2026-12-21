package com.design.pattenrs.adrianorabello.adapter.depois.infra.correios;

/**
 * Simula o SDK legado dos Correios (código de terceiro, NÃO podemos alterar).
 * CEP como int, peso em gramas e resposta como String "chave=valor;chave=valor".
 */
public class CorreiosWebService {

    public String calcPrecoPrazo(int cepOrigem, int cepDestino, int pesoGramas) {
        int precoCentavos = 1500 + (pesoGramas / 100) * 20;
        boolean mesmaRegiao = cepOrigem / 10_000_000 == cepDestino / 10_000_000;
        int prazo = mesmaRegiao ? 5 : 8;
        return "precoCentavos=" + precoCentavos + ";prazo=" + prazo;
    }
}
