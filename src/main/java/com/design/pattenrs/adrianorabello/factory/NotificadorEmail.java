package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Component;

@Component
public class NotificadorEmail {

    public void enviarNotificacaoEmail(String mensagem) {
        System.out.println("Enviando notificação por email: " + mensagem);
    }
}
