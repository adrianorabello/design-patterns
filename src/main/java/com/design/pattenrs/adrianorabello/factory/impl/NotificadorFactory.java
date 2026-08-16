package com.design.pattenrs.adrianorabello.factory.impl;


import com.design.pattenrs.adrianorabello.factory.TipoNotificacao;
import org.springframework.stereotype.Component;

@Component
public class NotificadorFactory {



    public NotificadorFactory() {

    }

    public Notificador getNotificador(TipoNotificacao tipoNotificacao) {
        switch (tipoNotificacao) {
            case EMAIL:
                return new NotificadorEmailImpl();
            case SMS:
                return new NotificadorSMSImpl();
            default:
                throw new IllegalArgumentException(String.format("Tipo de notificacao %s nao suportado", tipoNotificacao));
        }
    }
}
