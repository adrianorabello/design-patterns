package com.design.pattenrs.adrianorabello.factory;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificadorFactoryTest {

    private final NotificadorFactory  notificadorFactory = new NotificadorFactory();

    @Test
    void deveraCriarTipoNotificadorEmail(){
        Assertions.assertInstanceOf(NotificadorEmail.class, notificadorFactory.getNotificador(TipoNotificacao.EMAIL));
    }

    @Test
    void deveraCriarTipoNotificadorSMS(){
        Assertions.assertInstanceOf(NotificadorSMS.class, notificadorFactory.getNotificador(TipoNotificacao.SMS));
    }

    @Test
    void naoDeveraCriarTipoNotificador(){
        Assertions.assertThrows(IllegalArgumentException.class, () -> {notificadorFactory.getNotificador(TipoNotificacao.valueOf(""));});
    }

}
