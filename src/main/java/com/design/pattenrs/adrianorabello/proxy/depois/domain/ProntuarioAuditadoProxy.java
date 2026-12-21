package com.design.pattenrs.adrianorabello.proxy.depois.domain;

import java.util.List;

/**
 * Papel no padrão: Proxy (smart reference / auditoria).
 * NOVA DEMANDA: registra cada acesso permitido. Envolve qualquer Prontuario,
 * então nem ProntuarioReal nem ProntuarioProxy precisaram mudar.
 */
public class ProntuarioAuditadoProxy implements Prontuario {

    private final Prontuario alvo;
    private final Usuario usuario;
    private final String pacienteId;
    private final RegistroDeAuditoria auditoria;

    public ProntuarioAuditadoProxy(Prontuario alvo, Usuario usuario, String pacienteId, RegistroDeAuditoria auditoria) {
        this.alvo = alvo;
        this.usuario = usuario;
        this.pacienteId = pacienteId;
        this.auditoria = auditoria;
    }

    @Override
    public String paciente() {
        String paciente = alvo.paciente();
        registrar("paciente");
        return paciente;
    }

    @Override
    public List<String> alergias() {
        List<String> alergias = alvo.alergias(); // se o acesso for negado, a exceção sobe e nada é registrado
        registrar("alergias");
        return alergias;
    }

    @Override
    public List<Exame> exames() {
        List<Exame> exames = alvo.exames();
        registrar("exames");
        return exames;
    }

    private void registrar(String dado) {
        auditoria.registrar(usuario.nome() + " leu " + dado + " de " + pacienteId);
    }
}
