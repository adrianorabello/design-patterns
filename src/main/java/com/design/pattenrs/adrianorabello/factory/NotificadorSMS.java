package com.design.pattenrs.adrianorabello.factory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificadorSMS implements Notificador {

    private static final Logger log = LoggerFactory.getLogger(NotificadorSMS.class);

    @Override
    public TipoNotificacao tipo() {
        return TipoNotificacao.SMS;
    }

    @Override
    public void notificar(String mensagem) {
        log.info("Enviando notificação por SMS: {}", mensagem);
    }
}
