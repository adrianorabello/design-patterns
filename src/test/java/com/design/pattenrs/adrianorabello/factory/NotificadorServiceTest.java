package com.design.pattenrs.adrianorabello.factory;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;


public class NotificadorServiceTest {


    private final NotificadorService underTest = new NotificadorService();


    @Test
    void deveraEnviarNotificacaoEmail() {
        String mensagem = "Ola mundo";
        try (MockedConstruction<NotificadorEmail> mocked = Mockito.mockConstruction(NotificadorEmail.class)) {
            underTest.notificar(TipoNotificacao.EMAIL, mensagem);
            Assertions.assertEquals(1, mocked.constructed().size());
            NotificadorEmail notificadorEmail = mocked.constructed().get(0);
            Mockito.verify(notificadorEmail).notificarEmail(mensagem);
        }
    }


    @Test
    void deveraEnviarNotificacaoSMS() {
        String mensagem = "Ola mundo";
        try (MockedConstruction<NotificadorSMS> mocked = Mockito.mockConstruction(NotificadorSMS.class)) {
            underTest.notificar(TipoNotificacao.SMS, mensagem);
            Assertions.assertEquals(1, mocked.constructed().size());
            NotificadorSMS notificadorSMS = mocked.constructed().get(0);
            Mockito.verify(notificadorSMS).notificarSMS(mensagem);
        }
    }

    @Test
    void deveraLancarExcecaoQuandoTipoNaoSuportado() {
        String mensagem = "Ola mundo";
        IllegalArgumentException excecao = Assertions.assertThrows(IllegalArgumentException.class,
                () -> underTest.notificar(TipoNotificacao.valueOf("PUSH"), mensagem));
        Assertions.assertEquals("Tipo de notificacao PUSH nao suportado", excecao.getMessage());
    }


}
