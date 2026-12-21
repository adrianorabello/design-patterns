package com.design.pattenrs.adrianorabello.proxy.depois.domain;

import java.util.List;

/**
 * Papel no padrão: Subject.
 * Interface comum ao objeto real e aos proxies: o cliente não distingue um do outro.
 */
public interface Prontuario {

    String paciente();

    List<String> alergias();

    List<Exame> exames();
}
