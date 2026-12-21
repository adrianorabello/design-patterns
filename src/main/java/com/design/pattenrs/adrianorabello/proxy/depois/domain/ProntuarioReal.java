package com.design.pattenrs.adrianorabello.proxy.depois.domain;

import com.design.pattenrs.adrianorabello.proxy.depois.infra.DadosDoProntuario;
import com.design.pattenrs.adrianorabello.proxy.depois.infra.RepositorioDeProntuarios;

import java.util.List;

/**
 * Papel no padrão: RealSubject.
 * Caro de criar (carga completa no construtor) e sem nenhuma regra de acesso:
 * só sabe ser um prontuário.
 */
public class ProntuarioReal implements Prontuario {

    private final DadosDoProntuario dados;

    public ProntuarioReal(String pacienteId, RepositorioDeProntuarios repositorio) {
        this.dados = repositorio.carregar(pacienteId); // operação lenta
    }

    @Override
    public String paciente() {
        return dados.paciente();
    }

    @Override
    public List<String> alergias() {
        return dados.alergias();
    }

    @Override
    public List<Exame> exames() {
        return dados.exames();
    }
}
