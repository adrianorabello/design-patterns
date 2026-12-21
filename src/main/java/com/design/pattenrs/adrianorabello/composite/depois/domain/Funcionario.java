package com.design.pattenrs.adrianorabello.composite.depois.domain;

import java.math.BigDecimal;
import java.util.List;

/** Papel no padrão: Leaf. Responde às operações com os próprios dados, sem recursão. */
public record Funcionario(String nome, String cargo, BigDecimal salario) implements UnidadeOrganizacional {

    public Funcionario {
        if (salario == null || salario.signum() < 0) {
            throw new IllegalArgumentException("Salário inválido");
        }
    }

    @Override
    public BigDecimal custoMensal() {
        return salario;
    }

    @Override
    public int quantidadeDePessoas() {
        return 1;
    }

    @Override
    public List<String> organograma(int nivel) {
        return List.of("  ".repeat(nivel) + nome + " - " + cargo + " (R$ " + salario.toPlainString() + ")");
    }
}
