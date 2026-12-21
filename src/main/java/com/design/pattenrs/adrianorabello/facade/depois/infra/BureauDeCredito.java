package com.design.pattenrs.adrianorabello.facade.depois.infra;

import java.util.HashMap;
import java.util.Map;

/** Subsistema: bureau de crédito (simulado em memória). */
public class BureauDeCredito {

    private final Map<String, Integer> scores = new HashMap<>();

    public void registrarScore(String cpf, int score) {
        scores.put(cpf, score);
    }

    public int consultarScore(String cpf) {
        return scores.getOrDefault(cpf, 700);
    }
}
