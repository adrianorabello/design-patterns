package com.design.pattenrs.adrianorabello.proxy.antes.infra;

import com.design.pattenrs.adrianorabello.proxy.antes.domain.Exame;

import java.util.List;

public record DadosDoProntuario(String paciente, List<String> alergias, List<Exame> exames) {
}
