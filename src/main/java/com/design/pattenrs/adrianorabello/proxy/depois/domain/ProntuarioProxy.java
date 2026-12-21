package com.design.pattenrs.adrianorabello.proxy.depois.domain;

import com.design.pattenrs.adrianorabello.proxy.depois.infra.RepositorioDeProntuarios;

import java.util.List;

/**
 * Papel no padrão: Proxy (de proteção + virtual).
 * - Proteção: decide quem pode chamar cada operação.
 * - Virtual: só cria o ProntuarioReal (caro) no primeiro acesso PERMITIDO e reaproveita depois.
 */
public class ProntuarioProxy implements Prontuario {

    private final String pacienteId;
    private final Usuario usuario;
    private final RepositorioDeProntuarios repositorio;

    // Começa nulo: o objeto real ainda não existe.
    private ProntuarioReal real;

    public ProntuarioProxy(String pacienteId, Usuario usuario, RepositorioDeProntuarios repositorio) {
        this.pacienteId = pacienteId;
        this.usuario = usuario;
        this.repositorio = repositorio;
    }

    @Override
    public String paciente() {
        exigirPerfil(Perfil.MEDICO, Perfil.ENFERMEIRO);
        return real().paciente();
    }

    @Override
    public List<String> alergias() {
        exigirPerfil(Perfil.MEDICO, Perfil.ENFERMEIRO); // 1) controla o acesso...
        return real().alergias();                        // 2) ...e só então delega ao objeto real
    }

    @Override
    public List<Exame> exames() {
        exigirPerfil(Perfil.MEDICO);
        return real().exames();
    }

    /** Inicialização preguiçosa (lazy): é aqui que o proxy "virtual" economiza a carga. */
    private ProntuarioReal real() {
        if (real == null) {
            real = new ProntuarioReal(pacienteId, repositorio);
        }
        return real;
    }

    private void exigirPerfil(Perfil... permitidos) {
        for (Perfil permitido : permitidos) {
            if (usuario.perfil() == permitido) {
                return;
            }
        }
        throw new AcessoNegadoException(usuario.nome() + " (" + usuario.perfil() + ") sem permissão no prontuário " + pacienteId);
    }
}
