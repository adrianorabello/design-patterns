package com.design.pattenrs.adrianorabello.factory;


public class NotificadorSMS implements  Notificador{


    @Override
    public void notificar(String mensagem) {
        System.out.println(String.format("Enviando notificacao por SMS: %s", mensagem));
    }
}

