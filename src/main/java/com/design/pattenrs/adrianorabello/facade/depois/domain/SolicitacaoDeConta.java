package com.design.pattenrs.adrianorabello.facade.depois.domain;

public record SolicitacaoDeConta(String nome, String cpf, String email) {

    public SolicitacaoDeConta {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("CPF deve ter 11 dígitos");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido");
        }
    }
}
