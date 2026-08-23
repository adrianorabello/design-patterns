package com.design.pattenrs.adrianorabello.factory;

public interface Notificador {

    void notificar(String mensagem);

    TipoNotificacao tipo();
}
