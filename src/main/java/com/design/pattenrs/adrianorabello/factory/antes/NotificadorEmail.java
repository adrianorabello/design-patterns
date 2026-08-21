package com.design.pattenrs.adrianorabello.factory.antes;

/**
 * Versão "antes" da refatoração — mantida de propósito neste estado.
 *
 * <p>Sem interface, sem anotação do Spring, com nome de método próprio
 * ({@code enviarNotificacaoEmail}) que não combina com o do {@link NotificadorSMS}.
 * É essa divergência de nomes que torna o {@code switch} do service inevitável.
 */
public class NotificadorEmail {

    public void enviarNotificacaoEmail(String mensagem) {
        System.out.println("Enviando notificação por email: " + mensagem);
    }
}
