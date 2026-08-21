package com.design.pattenrs.adrianorabello.factory.antes;

/**
 * Versão "antes" da refatoração — mantida de propósito neste estado.
 *
 * <p>Repare que o método se chama {@code enviarNotificacaoSMS}, e não
 * {@code enviarNotificacaoEmail}. Não existe nenhum tipo capaz de guardar
 * "um ou outro", e nenhum nome de método em comum para chamar.
 */
public class NotificadorSMS {

    public void enviarNotificacaoSMS(String mensagem) {
        System.out.println("Enviando notificação por SMS: " + mensagem);
    }
}
