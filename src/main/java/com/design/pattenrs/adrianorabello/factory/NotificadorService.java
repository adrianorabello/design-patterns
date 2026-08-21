package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Service;

@Service
public class NotificadorService {

    private final NotificadorFactory notificadorFactory;

    public NotificadorService(NotificadorFactory notificadorFactory) {
        this.notificadorFactory = notificadorFactory;
    }

    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {
        Notificador notificador = notificadorFactory.criarNotificador(tipoNotificacao);
        notificador.notificar(mensagem);
    }
}
