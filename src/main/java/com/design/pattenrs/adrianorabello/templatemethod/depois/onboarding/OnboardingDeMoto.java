package com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding;

import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.Candidato;

import java.util.Optional;

/** Papel no padrão: ConcreteClass. */
public class OnboardingDeMoto extends OnboardingDeEntregador {

    @Override
    protected Optional<String> validarHabilitacao(Candidato candidato) {
        return candidato.possuiCategoria("A") ? Optional.empty() : Optional.of("CNH categoria A obrigatória");
    }

    @Override
    protected int anoMinimoDoVeiculo() {
        return 2015;
    }

    @Override
    protected int raioDeAtuacaoKm() {
        return 15;
    }
}
