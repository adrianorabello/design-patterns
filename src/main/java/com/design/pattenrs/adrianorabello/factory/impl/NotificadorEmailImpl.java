package com.design.pattenrs.adrianorabello.factory.impl;


public class NotificadorEmailImpl implements Notificador {

    public NotificadorEmailImpl() {}

    @Override
    public void notificar(String mensagem) {
        System.out.println("Enviando notificacao por email: " + mensagem);
    }
}
