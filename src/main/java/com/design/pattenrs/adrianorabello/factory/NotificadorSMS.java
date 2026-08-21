package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Component;

@Component
public class NotificadorSMS {

    public void enviarNotificacaoSMS(String mensagem) {
        System.out.println("Enviando notificação por SMS: " + mensagem);
    }
}
