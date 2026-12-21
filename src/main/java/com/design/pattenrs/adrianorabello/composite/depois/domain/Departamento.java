package com.design.pattenrs.adrianorabello.composite.depois.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Papel no padrão: Composite.
 * Guarda filhos do tipo Component e implementa cada operação delegando a eles.
 */
public class Departamento implements UnidadeOrganizacional {

    private final String nome;
    // UMA lista só, do tipo abstrato: aceita pessoas, departamentos e qualquer folha futura.
    private final List<UnidadeOrganizacional> membros = new ArrayList<>();

    public Departamento(String nome) {
        this.nome = nome;
    }

    /** Gerência de filhos só no Composite (abordagem "segura" do GoF). */
    public Departamento adicionar(UnidadeOrganizacional membro) {
        if (membro == this) {
            throw new IllegalArgumentException("Departamento não pode conter a si mesmo");
        }
        membros.add(membro);
        return this;
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public BigDecimal custoMensal() {
        // Delegação recursiva: cada filho sabe o próprio custo, seja folha ou outro departamento.
        return membros.stream()
                .map(UnidadeOrganizacional::custoMensal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public int quantidadeDePessoas() {
        return membros.stream().mapToInt(UnidadeOrganizacional::quantidadeDePessoas).sum();
    }

    @Override
    public List<String> organograma(int nivel) {
        List<String> linhas = new ArrayList<>();
        linhas.add("  ".repeat(nivel) + nome + " (R$ " + custoMensal().toPlainString() + ")");
        // Sem instanceof: o filho decide como se desenhar.
        membros.forEach(membro -> linhas.addAll(membro.organograma(nivel + 1)));
        return linhas;
    }
}
