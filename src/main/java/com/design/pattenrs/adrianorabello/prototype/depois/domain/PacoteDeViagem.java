package com.design.pattenrs.adrianorabello.prototype.depois.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Papel no padrão: Prototype (e ConcretePrototype do pacote comum).
 * O próprio objeto sabe se copiar. Ninguém de fora precisa de setters para isso.
 */
public class PacoteDeViagem {

    private final String nome;
    private final String destino;
    private int noites;
    private final BigDecimal diaria;
    private final Hospedagem hospedagem;
    private final List<Passeio> passeios;
    private String cliente;

    public PacoteDeViagem(String nome, String destino, int noites, BigDecimal diaria, Hospedagem hospedagem) {
        this.nome = nome;
        this.destino = destino;
        this.noites = noites;
        this.diaria = diaria;
        this.hospedagem = hospedagem;
        this.passeios = new ArrayList<>();
    }

    /**
     * Construtor de cópia: é aqui que mora a lógica de clonagem.
     * É protected para que as subclasses reaproveitem com super(origem).
     */
    protected PacoteDeViagem(PacoteDeViagem origem) {
        this.nome = origem.nome;
        this.destino = origem.destino;
        this.noites = origem.noites;
        this.diaria = origem.diaria;
        this.hospedagem = origem.hospedagem;            // record imutável: pode compartilhar
        this.passeios = new ArrayList<>(origem.passeios); // lista mutável: cópia profunda, sempre
        this.cliente = origem.cliente;
    }

    /** Operação do Prototype: cada subclasse sobrescreve e devolve o próprio tipo. */
    public PacoteDeViagem clonar() {
        return new PacoteDeViagem(this);
    }

    public void adicionarPasseio(Passeio passeio) {
        passeios.add(passeio);
    }

    public void alterarNoites(int noites) {
        this.noites = noites;
    }

    public void definirCliente(String cliente) {
        this.cliente = cliente;
    }

    public BigDecimal precoTotal() {
        BigDecimal total = diaria.multiply(BigDecimal.valueOf(noites));
        for (Passeio passeio : passeios) {
            total = total.add(passeio.preco());
        }
        return total;
    }

    public String nome() { return nome; }
    public String destino() { return destino; }
    public int noites() { return noites; }
    public Hospedagem hospedagem() { return hospedagem; }
    public List<Passeio> passeios() { return List.copyOf(passeios); }
    public String cliente() { return cliente; }
}
