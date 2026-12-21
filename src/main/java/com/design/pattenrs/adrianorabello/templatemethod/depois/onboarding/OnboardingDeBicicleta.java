package com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding;

import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.Candidato;

import java.util.Optional;

/**
 * Papel no padrão: ConcreteClass.
 * NOVA DEMANDA: bicicleta. Não exige CNH e desliga a vistoria pelo hook.
 * As etapas comuns (antecedentes, ativação) e a ordem vêm de graça da superclasse.
 */
public class OnboardingDeBicicleta extends OnboardingDeEntregador {

    @Override
    protected Optional<String> validarHabilitacao(Candidato candidato) {
        return Optional.empty(); // bicicleta não exige CNH
    }

    @Override
    protected boolean exigeVistoria() {
        return false; // HOOK sobrescrito: pula a etapa 3
    }

    @Override
    protected int anoMinimoDoVeiculo() {
        return 0; // não usado, porque não há vistoria
    }

    @Override
    protected int raioDeAtuacaoKm() {
        return 5;
    }
}
