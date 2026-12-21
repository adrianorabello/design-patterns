package com.design.pattenrs.adrianorabello.proxy.antes.application;

import com.design.pattenrs.adrianorabello.proxy.antes.domain.AcessoNegadoException;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.Exame;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.Perfil;
import com.design.pattenrs.adrianorabello.proxy.antes.domain.Usuario;
import com.design.pattenrs.adrianorabello.proxy.antes.infra.RepositorioDeProntuarios;

import java.util.List;

/**
 * Versão "sem padrão": regra de acesso, carga de dados e (no futuro) auditoria,
 * tudo misturado em cada método.
 */
public class ServicoDeProntuario {

    private final RepositorioDeProntuarios repositorio;

    public ServicoDeProntuario(RepositorioDeProntuarios repositorio) {
        this.repositorio = repositorio;
    }

    public List<String> consultarAlergias(Usuario usuario, String pacienteId) {
        // DOR: controle de acesso colado na regra de negócio...
        if (usuario.perfil() == Perfil.RECEPCIONISTA) {
            throw new AcessoNegadoException(usuario.nome() + " não pode ver alergias");
        }
        // DOR: ...e carga completa (com exames!) a cada chamada, sem cache.
        return repositorio.carregar(pacienteId).alergias();
    }

    public List<Exame> consultarExames(Usuario usuario, String pacienteId) {
        // DOR: o mesmo tipo de if, repetido com outra regra.
        if (usuario.perfil() != Perfil.MEDICO) {
            throw new AcessoNegadoException(usuario.nome() + " não pode ver exames");
        }
        return repositorio.carregar(pacienteId).exames();
    }
}
