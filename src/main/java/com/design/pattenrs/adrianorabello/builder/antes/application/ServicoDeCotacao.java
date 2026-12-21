package com.design.pattenrs.adrianorabello.builder.antes.application;

import com.design.pattenrs.adrianorabello.builder.antes.domain.Apolice;

import java.math.BigDecimal;

/**
 * Pacotes prontos do app. Repare em como as chamadas ficam ilegíveis:
 * para saber o que é cada true/false/null é preciso abrir a classe Apolice.
 */
public class ServicoDeCotacao {

    public Apolice cotarBasico(String segurado, String placa, BigDecimal valorDoVeiculo) {
        // DOR: só queremos terceiros + assistência, mas precisamos "preencher" todo o resto.
        return new Apolice(segurado, placa, valorDoVeiculo, false, false, new BigDecimal("50000"), 0, true, 0);
    }

    public Apolice cotarCompleto(String segurado, String placa, BigDecimal valorDoVeiculo, int classeDeBonus) {
        return new Apolice(segurado, placa, valorDoVeiculo, true, true, new BigDecimal("100000"), 7, true, classeDeBonus);
    }
}
