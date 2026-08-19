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
        NotificadorFactory notificadorFactory = new NotificadorFactory();
        Notificador notificador = notificadorFactory.getNotificador(tipoNotificacao);
        notificador.notificar(mensagem);
    }
}
