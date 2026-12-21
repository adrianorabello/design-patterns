package com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding;

import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.Candidato;

import java.util.Optional;

/** Papel no padrão: ConcreteClass. Só o que é específico de carro. */
public class OnboardingDeCarro extends OnboardingDeEntregador {

    @Override
    protected Optional<String> validarHabilitacao(Candidato candidato) {
        return candidato.possuiCategoria("B") ? Optional.empty() : Optional.of("CNH categoria B obrigatória");
    }

    @Override
    protected int anoMinimoDoVeiculo() {
        return 2012;
    }

    @Override
    protected int raioDeAtuacaoKm() {
        return 30;
    }
}
