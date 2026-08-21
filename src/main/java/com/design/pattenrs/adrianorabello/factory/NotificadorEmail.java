package com.design.pattenrs.adrianorabello.factory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificadorEmail implements Notificador {

    private static final Logger log = LoggerFactory.getLogger(NotificadorEmail.class);

    @Override
    public TipoNotificacao tipo() {
        return TipoNotificacao.EMAIL;
    }

    @Override
    public void notificar(String mensagem) {
        log.info("Enviando notificação por email: {}", mensagem);
    }
}
