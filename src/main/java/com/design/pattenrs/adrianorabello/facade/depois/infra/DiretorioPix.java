package com.design.pattenrs.adrianorabello.facade.depois.infra;

import java.util.HashMap;
import java.util.Map;

/** Subsistema NOVO (nova demanda): diretório de chaves PIX (simulado). */
public class DiretorioPix {

    private final Map<String, String> contaPorChave = new HashMap<>();

    public void registrarChave(String chave, String numeroDaConta) {
        contaPorChave.put(chave, numeroDaConta);
    }

    public String contaDaChave(String chave) {
        return contaPorChave.get(chave);
    }
}
