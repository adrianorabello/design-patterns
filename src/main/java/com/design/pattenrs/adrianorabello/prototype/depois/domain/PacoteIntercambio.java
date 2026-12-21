package com.design.pattenrs.adrianorabello.prototype.depois.domain;

import java.math.BigDecimal;

/**
 * Papel no padrão: ConcretePrototype.
 * NOVA DEMANDA: um tipo novo de pacote. Só ele sabe se clonar, e o catálogo não foi alterado.
 */
public class PacoteIntercambio extends PacoteDeViagem {

    private final String escola;
    private final String curso;
    private final BigDecimal valorDoCurso;

    public PacoteIntercambio(String nome, String destino, int noites, BigDecimal diaria, Hospedagem hospedagem,
                             String escola, String curso, BigDecimal valorDoCurso) {
        super(nome, destino, noites, diaria, hospedagem);
        this.escola = escola;
        this.curso = curso;
        this.valorDoCurso = valorDoCurso;
    }

    protected PacoteIntercambio(PacoteIntercambio origem) {
        super(origem);
        this.escola = origem.escola;
        this.curso = origem.curso;
        this.valorDoCurso = origem.valorDoCurso;
    }

    @Override
    public PacoteIntercambio clonar() {
        return new PacoteIntercambio(this);
    }

    @Override
    public BigDecimal precoTotal() {
        return super.precoTotal().add(valorDoCurso);
    }

    public String escola() { return escola; }
    public String curso() { return curso; }
}
