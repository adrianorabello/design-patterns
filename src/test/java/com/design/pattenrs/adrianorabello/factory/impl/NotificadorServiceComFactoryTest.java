package com.design.pattenrs.adrianorabello.factory.impl;

import com.design.pattenrs.adrianorabello.factory.TipoNotificacao;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;


class NotificadorServiceComFactoryTest {


    private final NotificadorServiceComFactory underTest = new NotificadorServiceComFactory();


    @Test
    void deveraNotificarPorEmail() {
        String mensagem = "Ola mundo";
        try (MockedConstruction<NotificadorEmailImpl> mocked = Mockito.mockConstruction(NotificadorEmailImpl.class)) {
            underTest.notificar(TipoNotificacao.EMAIL, mensagem);
            Assertions.assertEquals(1, mocked.constructed().size());
            NotificadorEmailImpl notificadorEmail = mocked.constructed().get(0);
            Mockito.verify(notificadorEmail).notificar(mensagem);
        }
    }


    @Test
    void deveraNotificarPorSMS() {
        String mensagem = "Ola mundo";
        try (MockedConstruction<NotificadorSMSImpl> mocked = Mockito.mockConstruction(NotificadorSMSImpl.class)) {
            underTest.notificar(TipoNotificacao.SMS, mensagem);
            Assertions.assertEquals(1, mocked.constructed().size());
            NotificadorSMSImpl notificadorSMS = mocked.constructed().get(0);
            Mockito.verify(notificadorSMS).notificar(mensagem);
        }
    }


    @Test
    void deveraLancarExcecaoQuandoTipoNaoSuportado() {
        String mensagem = "Ola mundo";
        IllegalArgumentException excecao = Assertions.assertThrows(IllegalArgumentException.class,
                () -> underTest.notificar(TipoNotificacao.PUSH, mensagem));
        Assertions.assertEquals("Tipo de notificacao PUSH nao suportado", excecao.getMessage());
    }

}
