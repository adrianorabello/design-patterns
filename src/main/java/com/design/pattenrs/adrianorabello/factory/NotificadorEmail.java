package com.design.pattenrs.adrianorabello.factory;


public class NotificadorEmail implements Notificador {

    @Override
    public void notificar( String mensagem) {
        System.out.println("Enviando notificacao por email: " + mensagem);
    }
}
