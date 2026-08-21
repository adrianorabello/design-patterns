package com.design.pattenrs.adrianorabello.factory;

public enum TipoNotificacao {
    EMAIL,
    SMS

    // Descomente ao vivo para demonstrar o PROBLEMA 5 (falha silenciosa):
    // o switch do NotificadorService nao trata PUSH, nao tem default,
    // e o compilador nao reclama. A mensagem some sem erro nenhum.
    // , PUSH
}
