package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Service;

@Service
public class NotificadorService {

    private final NotificadorEmail notificadorEmail;
    private final NotificadorSMS notificadorSMS;

    public NotificadorService(NotificadorEmail notificadorEmail, NotificadorSMS notificadorSMS) {
        this.notificadorEmail = notificadorEmail;
        this.notificadorSMS = notificadorSMS;
    }

    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {

        switch (tipoNotificacao) {
            case EMAIL:
                notificadorEmail.enviarNotificacaoEmail(mensagem);
                break;
            case SMS:
                notificadorSMS.enviarNotificacaoSMS(mensagem);
                break;
        }
    }
}
