package com.design.pattenrs.adrianorabello.factory.antes;

/**
 * Enum próprio do pacote {@code antes}, de propósito.
 *
 * <p>Durante o vídeo você vai adicionar {@code PUSH} aqui para mostrar a falha
 * silenciosa. Se esse enum fosse compartilhado com o pacote refatorado, adicionar
 * uma constante quebraria o {@code NotificadorFactorySpringTest} no meio da gravação.
 */
public enum TipoNotificacao {
    EMAIL,
    SMS

    // Descomente ao vivo para demonstrar o PROBLEMA 5 (falha silenciosa):
    // , PUSH
}
