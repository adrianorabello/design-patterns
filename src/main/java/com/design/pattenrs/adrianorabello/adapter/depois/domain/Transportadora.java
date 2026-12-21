package com.design.pattenrs.adrianorabello.adapter.depois.domain;

/**
 * Papel no padrão: Target.
 * É a interface na "língua do nosso domínio". O checkout só conhece ela.
 */
public interface Transportadora {

    String nome();

    CotacaoDeFrete cotar(Remessa remessa);
}
