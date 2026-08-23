package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Component;

@Component
public class NotificadorSMS implements Notificador {

    @Override
    public void notificar(String mensagem) {
        System.out.println("Enviando notificação por SMS: " + mensagem);
    }

    @Override
    public TipoNotificacao tipo() {
        return TipoNotificacao.SMS;
    }
}
