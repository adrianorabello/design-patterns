package com.design.pattenrs.adrianorabello.factory;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class NotificadorFactoryTest {

    private final NotificadorFactory underTest =
            new NotificadorFactory(List.of(new NotificadorEmail(), new NotificadorSMS()));

    @Test
    void deveraCriarONotificadorDeEmail() {
        assertThat(underTest.criarNotificador(TipoNotificacao.EMAIL)).isInstanceOf(NotificadorEmail.class);
    }

    @Test
    void deveraCriarONotificadorDeSMS() {
        assertThat(underTest.criarNotificador(TipoNotificacao.SMS)).isInstanceOf(NotificadorSMS.class);
    }

    @Test
    void deveraFalharQuandoOTipoForNulo() {
        assertThatThrownBy(() -> underTest.criarNotificador(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Tipo de notificação não pode ser nulo");
    }

    @Test
    void deveraFalharQuandoNaoExistirNotificadorParaOTipo() {
        NotificadorFactory semSMS = new NotificadorFactory(List.of(new NotificadorEmail()));

        assertThatThrownBy(() -> semSMS.criarNotificador(TipoNotificacao.SMS))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SMS");
    }

    @Test
    void deveraFalharQuandoDoisNotificadoresDeclararemOMesmoTipo() {
        List<Notificador> duplicados = List.of(new NotificadorEmail(), new NotificadorEmail());
        assertThatThrownBy(() -> new NotificadorFactory(duplicados))
                .isInstanceOf(IllegalStateException.class);
    }
}
