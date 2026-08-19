package com.design.pattenrs.adrianorabello.factory;


public class NotificadorService {



    public NotificadorService() {

    }


    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {
        switch (tipoNotificacao) {
            case EMAIL:
                NotificadorEmail notificadorEmail = new NotificadorEmail();
                notificadorEmail.notificarEmail(mensagem);
                break;
            case SMS:
                NotificadorSMS notificadorSMS = new NotificadorSMS();
                notificadorSMS.notificarSMS(mensagem);
                break;
            default:
                throw new IllegalArgumentException("Tipo de notificacao " + tipoNotificacao + " nao suportado");
        }
    }
}
