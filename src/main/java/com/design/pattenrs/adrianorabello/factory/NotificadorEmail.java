package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Component;

@Component
public class NotificadorEmail implements Notificador {

    @Override
    public void notificar(String mensagem) {
        System.out.println("Enviando notificação por email: " + mensagem);
    }

    @Override
    public TipoNotificacao tipo() {
        return TipoNotificacao.EMAIL;
    }

}
