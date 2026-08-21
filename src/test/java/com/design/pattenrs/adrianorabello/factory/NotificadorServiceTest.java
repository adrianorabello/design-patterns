package com.design.pattenrs.adrianorabello.factory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificadorServiceTest {


    @InjectMocks
    private NotificadorService notificadorService;

    @Mock
    private NotificadorEmail notificadorEmail;

    @Mock
    private NotificadorSMS notificadorSMS;


    @Test
    void deveraEnviarNotificacaoPorEmail() {
        notificadorService.notificar(TipoNotificacao.EMAIL, "Ola mundo");
        Mockito.verify(notificadorEmail).enviarNotificacaoEmail("Ola mundo");
        Mockito.verifyNoInteractions(notificadorSMS);
    }

    @Test
    void deveraEnviarNotificacaoPorSMS() {
        notificadorService.notificar(TipoNotificacao.SMS, "Ola mundo");
        Mockito.verify(notificadorSMS).enviarNotificacaoSMS("Ola mundo");
        Mockito.verifyNoInteractions(notificadorEmail);
    }
}
