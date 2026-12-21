package com.design.pattenrs.adrianorabello.proxy.depois.application;

import com.design.pattenrs.adrianorabello.proxy.depois.domain.Prontuario;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.ProntuarioAuditadoProxy;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.ProntuarioProxy;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.RegistroDeAuditoria;
import com.design.pattenrs.adrianorabello.proxy.depois.domain.Usuario;
import com.design.pattenrs.adrianorabello.proxy.depois.infra.RepositorioDeProntuarios;

/**
 * Papel no padrão: Client / ponto de criação.
 * Devolve um Prontuario. Quem recebe não sabe que é um proxy (nem que há dois empilhados).
 */
public class ServicoDeProntuario {

    private final RepositorioDeProntuarios repositorio;
    private final RegistroDeAuditoria auditoria;

    public ServicoDeProntuario(RepositorioDeProntuarios repositorio, RegistroDeAuditoria auditoria) {
        this.repositorio = repositorio;
        this.auditoria = auditoria;
    }

    public Prontuario abrir(Usuario usuario, String pacienteId) {
        Prontuario protegido = new ProntuarioProxy(pacienteId, usuario, repositorio);
        return new ProntuarioAuditadoProxy(protegido, usuario, pacienteId, auditoria);
    }
}
