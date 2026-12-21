package com.design.pattenrs.adrianorabello.templatemethod.depois.domain;

/**
 * @param categoriaCnh categorias da CNH ("A", "B", "AB"...) ou null se não tiver
 * @param anoDoVeiculo ano de fabricação (0 quando não se aplica)
 */
public record Candidato(String nome, boolean antecedentesLimpos, String categoriaCnh, int anoDoVeiculo) {

    public Candidato {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
    }

    public boolean possuiCategoria(String categoria) {
        return categoriaCnh != null && categoriaCnh.contains(categoria);
    }
}
