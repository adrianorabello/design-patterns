package com.design.pattenrs.adrianorabello.templatemethod.antes.onboarding;

import com.design.pattenrs.adrianorabello.templatemethod.antes.domain.Candidato;
import com.design.pattenrs.adrianorabello.templatemethod.antes.domain.ResultadoDoOnboarding;

import java.util.ArrayList;
import java.util.List;

/**
 * Versão "sem padrão": o processo inteiro, do começo ao fim, nesta classe.
 * DOR: o outro fluxo tem uma cópia quase idêntica deste método.
 */
public class OnboardingDeCarro {

    public ResultadoDoOnboarding executar(Candidato candidato) {
        List<String> etapas = new ArrayList<>();

        // 1) documentos (varia)
        if (!candidato.possuiCategoria("B")) {
            return ResultadoDoOnboarding.reprovado("CNH categoria B obrigatória", etapas);
        }
        etapas.add("Documentos validados");

        // 2) antecedentes (DOR: idêntico no outro fluxo)
        if (!candidato.antecedentesLimpos()) {
            return ResultadoDoOnboarding.reprovado("Antecedentes criminais pendentes", etapas);
        }
        etapas.add("Antecedentes verificados");

        // 3) vistoria (varia só o ano)
        if (candidato.anoDoVeiculo() < 2012) {
            return ResultadoDoOnboarding.reprovado("Veículo anterior a 2012", etapas);
        }
        etapas.add("Veículo vistoriado");

        // 4) área (varia só o número)
        etapas.add("Área definida: 30 km");

        // 5) ativação (DOR: idêntico no outro fluxo)
        etapas.add("Cadastro ativado");
        return ResultadoDoOnboarding.aprovado(etapas, 30);
    }
}
