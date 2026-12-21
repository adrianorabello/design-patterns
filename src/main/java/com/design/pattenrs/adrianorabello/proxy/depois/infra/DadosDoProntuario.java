package com.design.pattenrs.adrianorabello.proxy.depois.infra;

import com.design.pattenrs.adrianorabello.proxy.depois.domain.Exame;

import java.util.List;

public record DadosDoProntuario(String paciente, List<String> alergias, List<Exame> exames) {
}
