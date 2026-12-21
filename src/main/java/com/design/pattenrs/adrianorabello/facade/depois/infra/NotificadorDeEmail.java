package com.design.pattenrs.adrianorabello.facade.depois.infra;

import java.util.ArrayList;
import java.util.List;

/** Subsistema: envio de e-mails (simulado: guarda as mensagens enviadas). */
public class NotificadorDeEmail {

    private final List<String> enviados = new ArrayList<>();

    public void enviar(String para, String mensagem) {
        enviados.add(para + ": " + mensagem);
    }

    public List<String> enviados() {
        return List.copyOf(enviados);
    }
}
