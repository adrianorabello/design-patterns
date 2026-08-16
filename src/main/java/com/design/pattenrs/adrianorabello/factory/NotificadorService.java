package com.design.pattenrs.adrianorabello.factory;


public class NotificadorService {


    public NotificadorService() {
    }

    // PROBLEMA 1 - Acoplamento: o service da "new" em cada notificador, entao ele precisa conhecer
    // todas as classes concretas e como construir cada uma. Quem envia a mensagem virou responsavel
    // tambem por criar o objeto - duas responsabilidades no mesmo lugar.

    // PROBLEMA 2 - Aberto/Fechado (OCP): cada tipo novo de notificacao obriga a abrir esta classe,
    // mexer no switch e testar tudo de novo. A Factory isola essa decisao em um unico ponto:
    // o service passa a pedir "me da um Notificador" e trabalha so com a interface.

    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {

        switch (tipoNotificacao) {
            case EMAIL:
                NotificadorEmail notificadorEmail = new NotificadorEmail();
                notificadorEmail.enviarNotificacaoEmail(mensagem);
                break;
            case SMS:
                NotificadorSMS notificadorSMS = new NotificadorSMS();
                notificadorSMS.enviarNotificacaoSMS(mensagem);
                break;
            default:
                throw new IllegalArgumentException(String.format("Tipo de notificacao %s nao suportado", tipoNotificacao));
        }
    }
}
