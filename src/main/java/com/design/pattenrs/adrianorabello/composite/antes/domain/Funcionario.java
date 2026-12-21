package com.design.pattenrs.adrianorabello.composite.antes.domain;

import java.math.BigDecimal;

public record Funcionario(String nome, String cargo, BigDecimal salario) {

    public Funcionario {
        if (salario == null || salario.signum() < 0) {
            throw new IllegalArgumentException("Salário inválido");
        }
    }
}
