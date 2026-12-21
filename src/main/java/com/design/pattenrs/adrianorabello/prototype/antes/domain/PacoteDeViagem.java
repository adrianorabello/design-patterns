package com.design.pattenrs.adrianorabello.prototype.antes.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Pacote "sem padrão". Tem construtor vazio e setters para TODOS os campos
 * porque quem copia (o catálogo) precisa ler e escrever tudo por fora.
 */
public class PacoteDeViagem {

    private String nome;
    private String destino;
    private int noites;
    private BigDecimal diaria;
    private Hospedagem hospedagem;
    private List<Passeio> passeios = new ArrayList<>();
    private String cliente;

    public PacoteDeViagem() {
    }

    public PacoteDeViagem(String nome, String destino, int noites, BigDecimal diaria, Hospedagem hospedagem) {
        this.nome = nome;
        this.destino = destino;
        this.noites = noites;
        this.diaria = diaria;
        this.hospedagem = hospedagem;
    }

    public void adicionarPasseio(Passeio passeio) {
        passeios.add(passeio);
    }

    public BigDecimal precoTotal() {
        BigDecimal total = diaria.multiply(BigDecimal.valueOf(noites));
        for (Passeio passeio : passeios) {
            total = total.add(passeio.preco());
        }
        return total;
    }

    // DOR: setters existem só para permitir a cópia por fora da classe (quebra o encapsulamento).
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public int getNoites() { return noites; }
    public void setNoites(int noites) { this.noites = noites; }
    public BigDecimal getDiaria() { return diaria; }
    public void setDiaria(BigDecimal diaria) { this.diaria = diaria; }
    public Hospedagem getHospedagem() { return hospedagem; }
    public void setHospedagem(Hospedagem hospedagem) { this.hospedagem = hospedagem; }
    public List<Passeio> getPasseios() { return passeios; }
    public void setPasseios(List<Passeio> passeios) { this.passeios = passeios; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
}
