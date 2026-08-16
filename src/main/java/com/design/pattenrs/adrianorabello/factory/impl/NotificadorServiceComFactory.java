package com.design.pattenrs.adrianorabello.factory.impl;


import com.design.pattenrs.adrianorabello.factory.TipoNotificacao;
import org.springframework.stereotype.Service;


public class NotificadorServiceComFactory {



    public NotificadorServiceComFactory() {

    }

    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {
        NotificadorFactory notificadorFactory = new NotificadorFactory();
        Notificador notificador = notificadorFactory.getNotificador(tipoNotificacao);
        notificador.notificar(mensagem);
    }


}

