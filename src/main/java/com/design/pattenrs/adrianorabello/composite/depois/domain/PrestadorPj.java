package com.design.pattenrs.adrianorabello.composite.depois.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Papel no padrão: Leaf.
 * NOVA DEMANDA: um novo tipo de membro é só uma nova folha. Departamento e clientes não mudam.
 */
public record PrestadorPj(String nome, String empresa, BigDecimal valorMensal) implements UnidadeOrganizacional {

    public PrestadorPj {
        if (valorMensal == null || valorMensal.signum() < 0) {
            throw new IllegalArgumentException("Valor do contrato inválido");
        }
    }

    @Override
    public BigDecimal custoMensal() {
        return valorMensal;
    }

    @Override
    public int quantidadeDePessoas() {
        return 1;
    }

    @Override
    public List<String> organograma(int nivel) {
        return List.of("  ".repeat(nivel) + nome + " - PJ (" + empresa + ") (R$ " + valorMensal.toPlainString() + ")");
    }
}
