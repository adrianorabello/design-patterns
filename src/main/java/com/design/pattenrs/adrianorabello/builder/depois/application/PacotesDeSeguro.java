package com.design.pattenrs.adrianorabello.builder.depois.application;

import com.design.pattenrs.adrianorabello.builder.depois.domain.Apolice;

import java.math.BigDecimal;

/**
 * Papel no padrão: Director.
 * Conhece a "receita" (a sequência de passos) de cada pacote, mas não sabe montar a Apolice:
 * só dirige o Builder. Devolve o Builder para que o cliente ainda possa personalizar
 * (por exemplo, aplicar a classe de bônus) antes do build().
 */
public class PacotesDeSeguro {

    public Apolice.Builder basico(String segurado, String placa, BigDecimal valorDoVeiculo) {
        return Apolice.builder(segurado, placa, valorDoVeiculo)
                .comTerceiros(new BigDecimal("50000"))
                .comAssistencia24h();
    }

    public Apolice.Builder completo(String segurado, String placa, BigDecimal valorDoVeiculo) {
        return Apolice.builder(segurado, placa, valorDoVeiculo)
                .comColisao()
                .comRoubo()
                .comTerceiros(new BigDecimal("100000"))
                .comCarroReserva(7)
                .comAssistencia24h();
    }
}
