package com.design.pattenrs.adrianorabello.factory;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class NotificadorServiceTest {

    private final NotificadorFactory notificadorFactory = Mockito.mock(NotificadorFactory.class);
    private final Notificador notificador = Mockito.mock(Notificador.class);
    private final NotificadorService underTest = new NotificadorService(notificadorFactory);

    @Test
    void deveraDelegarAMensagemAoNotificadorDeEmail() {
        Mockito.when(notificadorFactory.criarNotificador(TipoNotificacao.EMAIL)).thenReturn(notificador);
        underTest.notificar(TipoNotificacao.EMAIL, "Ola mundo");
        Mockito.verify(notificador).notificar("Ola mundo");
    }

    @Test
    void deveraDelegarAMensagemAoNotificadorDeSMS() {
        Mockito.when(notificadorFactory.criarNotificador(TipoNotificacao.SMS)).thenReturn(notificador);
        underTest.notificar(TipoNotificacao.SMS, "Ola mundo");
        Mockito.verify(notificador).notificar("Ola mundo");
    }

    @Test
    void deveraPropagarOErroQuandoAFactoryNaoResolveOTipo() {
        Mockito.when(notificadorFactory.criarNotificador(TipoNotificacao.SMS))
                .thenThrow(new IllegalArgumentException("Nenhum notificador para o tipo SMS"));

        assertThatThrownBy(() -> underTest.notificar(TipoNotificacao.SMS, "Ola mundo"))
                .isInstanceOf(IllegalArgumentException.class);

        Mockito.verifyNoInteractions(notificador);
    }
}
