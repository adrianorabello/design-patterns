package com.design.pattenrs.adrianorabello.proxy.depois.infra;

import java.util.HashMap;
import java.util.Map;

/**
 * Simula o repositório lento (sistema de imagens/exames).
 * Conta quantas cargas completas foram feitas, para tornar o custo visível.
 */
public class RepositorioDeProntuarios {

    private final Map<String, DadosDoProntuario> dados = new HashMap<>();
    private int carregamentos;

    public void salvar(String pacienteId, DadosDoProntuario prontuario) {
        dados.put(pacienteId, prontuario);
    }

    public DadosDoProntuario carregar(String pacienteId) {
        DadosDoProntuario prontuario = dados.get(pacienteId);
        if (prontuario == null) {
            throw new IllegalArgumentException("Paciente inexistente: " + pacienteId);
        }
        carregamentos++;
        return prontuario;
    }

    public int carregamentos() {
        return carregamentos;
    }
}
