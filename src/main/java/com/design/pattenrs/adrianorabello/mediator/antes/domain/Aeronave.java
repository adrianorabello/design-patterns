package com.design.pattenrs.adrianorabello.mediator.antes.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static com.design.pattenrs.adrianorabello.mediator.antes.domain.EstadoDaAeronave.*;

/**
 * Versão "sem padrão": cada aeronave conhece TODAS as outras (lista de tráfego compartilhada)
 * e coordena o uso da pista sozinha.
 */
public class Aeronave {

    private final String prefixo;
    private EstadoDaAeronave estado;
    private long senhaDeEspera;

    // DOR: referência para todas as outras aeronaves (malha N x N).
    private final List<Aeronave> trafego;
    private final List<String> comunicacoes;

    public Aeronave(String prefixo, EstadoDaAeronave estadoInicial, List<Aeronave> trafego, List<String> comunicacoes) {
        this.prefixo = prefixo;
        this.estado = estadoInicial;
        this.trafego = trafego;
        this.comunicacoes = comunicacoes;
        trafego.add(this);
    }

    public void solicitarPouso() {
        exigirEstado(EM_VOO);
        if (pistaLivre()) {
            estado = POUSANDO;
            comunicacoes.add(prefixo + " autorizada a pousar");
        } else {
            estado = AGUARDANDO_POUSO;
            senhaDeEspera = proximaSenha();
            comunicacoes.add(prefixo + " aguardando para pousar");
        }
    }

    public void solicitarDecolagem() {
        exigirEstado(EM_SOLO);
        if (pistaLivre()) {
            estado = DECOLANDO;
            comunicacoes.add(prefixo + " autorizada a decolar");
        } else {
            estado = AGUARDANDO_DECOLAGEM;
            senhaDeEspera = proximaSenha();
            comunicacoes.add(prefixo + " aguardando para decolar");
        }
    }

    public void liberarPista() {
        exigirEstado(POUSANDO, DECOLANDO);
        estado = (estado == POUSANDO) ? EM_SOLO : PARTIU;

        // DOR: a aeronave decide quem é a próxima (regra de prioridade dentro dela)...
        Optional<Aeronave> proxima = primeiraNaFila(AGUARDANDO_POUSO).or(() -> primeiraNaFila(AGUARDANDO_DECOLAGEM));
        proxima.ifPresent(outra -> {
            // DOR: ...e altera o estado de OUTRA aeronave diretamente.
            if (outra.estado == AGUARDANDO_POUSO) {
                outra.estado = POUSANDO;
                comunicacoes.add(outra.prefixo + " autorizada a pousar");
            } else {
                outra.estado = DECOLANDO;
                comunicacoes.add(outra.prefixo + " autorizada a decolar");
            }
        });
    }

    // DOR: para saber se a pista está livre, pergunta a todas as outras.
    private boolean pistaLivre() {
        return trafego.stream().noneMatch(a -> a != this && (a.estado == POUSANDO || a.estado == DECOLANDO));
    }

    private Optional<Aeronave> primeiraNaFila(EstadoDaAeronave tipoDeEspera) {
        return trafego.stream()
                .filter(a -> a.estado == tipoDeEspera)
                .min(Comparator.comparingLong(a -> a.senhaDeEspera));
    }

    private long proximaSenha() {
        return trafego.stream().mapToLong(a -> a.senhaDeEspera).max().orElse(0) + 1;
    }

    private void exigirEstado(EstadoDaAeronave... permitidos) {
        for (EstadoDaAeronave permitido : permitidos) {
            if (estado == permitido) {
                return;
            }
        }
        throw new IllegalStateException(prefixo + " não pode fazer isso no estado " + estado);
    }

    public String prefixo() { return prefixo; }
    public EstadoDaAeronave estado() { return estado; }
}
