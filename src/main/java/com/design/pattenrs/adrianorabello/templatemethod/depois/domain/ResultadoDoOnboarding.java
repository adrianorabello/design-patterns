package com.design.pattenrs.adrianorabello.templatemethod.depois.domain;

import java.util.List;

public record ResultadoDoOnboarding(boolean aprovado, String motivo, List<String> etapasConcluidas, Integer raioKm) {

    public static ResultadoDoOnboarding aprovado(List<String> etapas, int raioKm) {
        return new ResultadoDoOnboarding(true, null, List.copyOf(etapas), raioKm);
    }

    public static ResultadoDoOnboarding reprovado(String motivo, List<String> etapas) {
        return new ResultadoDoOnboarding(false, motivo, List.copyOf(etapas), null);
    }
}
