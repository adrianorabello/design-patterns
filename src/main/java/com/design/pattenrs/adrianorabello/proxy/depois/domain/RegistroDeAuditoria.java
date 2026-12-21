package com.design.pattenrs.adrianorabello.proxy.depois.domain;

import java.util.ArrayList;
import java.util.List;

/** Registro de auditoria LGPD (simulado em memória). */
public class RegistroDeAuditoria {

    private final List<String> entradas = new ArrayList<>();

    public void registrar(String entrada) {
        entradas.add(entrada);
    }

    public List<String> entradas() {
        return List.copyOf(entradas);
    }
}
