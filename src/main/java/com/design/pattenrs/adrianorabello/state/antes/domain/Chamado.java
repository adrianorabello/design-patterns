package com.design.pattenrs.adrianorabello.state.antes.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Versão "sem padrão": o estado é um enum e cada método verifica "em que estado estou?".
 */
public class Chamado {

    private final String titulo;
    private Status status = Status.ABERTO;
    private String agente;
    private String solucao;
    private final List<Status> historico = new ArrayList<>(List.of(Status.ABERTO));

    public Chamado(String titulo) {
        this.titulo = titulo;
    }

    public void atender(String agente) {
        // DOR: todo método começa com a mesma pergunta sobre o status...
        if (status != Status.ABERTO) {
            throw naoPermitido("atender");
        }
        if (agente == null || agente.isBlank()) {
            throw new IllegalArgumentException("Agente é obrigatório");
        }
        this.agente = agente;
        mudarPara(Status.EM_ATENDIMENTO);
    }

    public void solicitarInformacao() {
        if (status != Status.EM_ATENDIMENTO) {
            throw naoPermitido("solicitar informação em");
        }
        mudarPara(Status.AGUARDANDO_CLIENTE);
    }

    public void responderCliente() {
        if (status != Status.AGUARDANDO_CLIENTE) {
            throw naoPermitido("registrar resposta em");
        }
        mudarPara(Status.EM_ATENDIMENTO);
    }

    public void resolver(String solucao) {
        if (status != Status.EM_ATENDIMENTO) {
            throw naoPermitido("resolver");
        }
        if (solucao == null || solucao.isBlank()) {
            throw new IllegalArgumentException("Solução é obrigatória");
        }
        this.solucao = solucao;
        mudarPara(Status.RESOLVIDO);
    }

    public void reabrir() {
        if (status != Status.RESOLVIDO) {
            throw naoPermitido("reabrir");
        }
        this.solucao = null;
        mudarPara(Status.EM_ATENDIMENTO);
    }

    public void fechar() {
        if (status != Status.RESOLVIDO) {
            throw naoPermitido("fechar");
        }
        mudarPara(Status.FECHADO);
    }

    // DOR: ...e o comportamento que varia por estado vira switch. Estado novo = revisar tudo.
    public String sla() {
        return switch (status) {
            case ABERTO -> "4h para primeiro atendimento";
            case EM_ATENDIMENTO -> "24h para solução";
            case AGUARDANDO_CLIENTE -> "pausado";
            case RESOLVIDO -> "fecha automaticamente em 72h";
            case FECHADO -> "encerrado";
        };
    }

    private void mudarPara(Status novo) {
        status = novo;
        historico.add(novo);
    }

    private IllegalStateException naoPermitido(String acao) {
        return new IllegalStateException("Não é possível " + acao + " um chamado " + status);
    }

    public String titulo() { return titulo; }
    public Status status() { return status; }
    public String agente() { return agente; }
    public String solucao() { return solucao; }
    public List<Status> historico() { return List.copyOf(historico); }
}
