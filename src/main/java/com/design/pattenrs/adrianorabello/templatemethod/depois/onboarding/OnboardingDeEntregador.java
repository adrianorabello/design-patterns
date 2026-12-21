package com.design.pattenrs.adrianorabello.templatemethod.depois.onboarding;

import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.Candidato;
import com.design.pattenrs.adrianorabello.templatemethod.depois.domain.ResultadoDoOnboarding;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Papel no padrão: AbstractClass.
 * Dona do ESQUELETO do processo. As subclasses só preenchem os passos que variam.
 */
public abstract class OnboardingDeEntregador {

    /**
     * TEMPLATE METHOD. É final para que nenhuma subclasse mude a ordem das etapas
     * nem pule a checagem de antecedentes.
     */
    public final ResultadoDoOnboarding executar(Candidato candidato) {
        List<String> etapas = new ArrayList<>();

        // 1) passo PRIMITIVO (abstrato): cada veículo sabe qual habilitação exige
        Optional<String> problemaNaHabilitacao = validarHabilitacao(candidato);
        if (problemaNaHabilitacao.isPresent()) {
            return ResultadoDoOnboarding.reprovado(problemaNaHabilitacao.get(), etapas);
        }
        etapas.add("Documentos validados");

        // 2) passo COMUM: implementado uma única vez, aqui
        if (!candidato.antecedentesLimpos()) {
            return ResultadoDoOnboarding.reprovado("Antecedentes criminais pendentes", etapas);
        }
        etapas.add("Antecedentes verificados");

        // 3) HOOK: por padrão há vistoria; a subclasse pode desligar
        if (exigeVistoria()) {
            if (candidato.anoDoVeiculo() < anoMinimoDoVeiculo()) {
                return ResultadoDoOnboarding.reprovado("Veículo anterior a " + anoMinimoDoVeiculo(), etapas);
            }
            etapas.add("Veículo vistoriado");
        }

        // 4) passo PRIMITIVO
        etapas.add("Área definida: " + raioDeAtuacaoKm() + " km");

        // 5) passo COMUM
        etapas.add("Cadastro ativado");
        return ResultadoDoOnboarding.aprovado(etapas, raioDeAtuacaoKm());
    }

    // ---- Operações primitivas: OBRIGATÓRIAS para toda subclasse ----

    /** Devolve o motivo da reprovação, ou vazio se a habilitação está ok. */
    protected abstract Optional<String> validarHabilitacao(Candidato candidato);

    protected abstract int anoMinimoDoVeiculo();

    protected abstract int raioDeAtuacaoKm();

    // ---- Hook: OPCIONAL, com comportamento padrão ----

    protected boolean exigeVistoria() {
        return true;
    }
}
