package com.design.pattenrs.adrianorabello.factory;

public class NotificadorFactory {

    public NotificadorFactory(){

    }

    public Notificador getNotificador(TipoNotificacao tipoNotificacao) {

        switch (tipoNotificacao) {
            case EMAIL:
                return  new NotificadorEmail();
            case SMS:
               return new NotificadorSMS();
            default:
                throw new IllegalArgumentException(String.format("Tipo de notificacao %s nao suportado", tipoNotificacao));
        }

    }
}
