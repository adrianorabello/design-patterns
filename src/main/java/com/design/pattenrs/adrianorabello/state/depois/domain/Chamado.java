package com.design.pattenrs.adrianorabello.state.depois.domain;

import com.design.pattenrs.adrianorabello.state.depois.domain.estado.Aberto;
import com.design.pattenrs.adrianorabello.state.depois.domain.estado.EstadoDoChamado;

import java.util.ArrayList;
import java.util.List;

/**
 * Papel no padrão: Context.
 * Não tem nenhum if sobre status: cada ação é delegada ao objeto de estado atual.
 */
public class Chamado {

    private final String titulo;
    private EstadoDoChamado estado = new Aberto();
    private String agente;
    private String solucao;
    private final List<Status> historico = new ArrayList<>(List.of(Status.ABERTO));

    public Chamado(String titulo) {
        this.titulo = titulo;
    }

    // ---- Ações: delegação pura ao estado atual ----
    public void atender(String agente) { estado.atender(this, agente); }
    public void solicitarInformacao() { estado.solicitarInformacao(this); }
    public void responderCliente() { estado.responderCliente(this); }
    public void resolver(String solucao) { estado.resolver(this, solucao); }
    public void reabrir() { estado.reabrir(this); }
    public void fechar() { estado.fechar(this); }
    public void escalar() { estado.escalar(this); }

    /** Comportamento que varia por estado: sem switch. */
    public String sla() { return estado.sla(); }

    // ---- Usados pelos estados para fazer a transição e atualizar dados ----
    public void mudarPara(EstadoDoChamado novo) {
        this.estado = novo;
        historico.add(novo.status());
    }

    public void definirAgente(String agente) { this.agente = agente; }

    public void definirSolucao(String solucao) { this.solucao = solucao; }

    public String titulo() { return titulo; }
    public Status status() { return estado.status(); }
    public String agente() { return agente; }
    public String solucao() { return solucao; }
    public List<Status> historico() { return List.copyOf(historico); }
}
