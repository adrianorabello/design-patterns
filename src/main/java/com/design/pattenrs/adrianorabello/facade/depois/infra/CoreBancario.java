package com.design.pattenrs.adrianorabello.facade.depois.infra;

import java.util.LinkedHashMap;
import java.util.Map;

/** Subsistema: core bancário (simulado em memória). */
public class CoreBancario {

    private final Map<String, String> titularPorConta = new LinkedHashMap<>();
    private int sequencial;

    public String criarConta(String cpf, String nome) {
        String numero = "0001-" + (++sequencial);
        titularPorConta.put(numero, cpf);
        return numero;
    }

    public int quantidadeDeContas() {
        return titularPorConta.size();
    }
}
