package com.design.pattenrs.adrianorabello.factory.impl;

import org.springframework.stereotype.Component;


public class NotificadorSMSImpl implements Notificador {

    @Override
    public void notificar(String mensagem) {
        System.out.println("Enviando notificacao por SMS: " + mensagem);
    }
}
