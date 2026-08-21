package com.design.pattenrs.adrianorabello.factory;

public interface Notificador {

    TipoNotificacao tipo();

    void notificar(String mensagem);
}
