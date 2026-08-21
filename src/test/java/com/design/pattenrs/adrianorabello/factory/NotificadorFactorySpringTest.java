package com.design.pattenrs.adrianorabello.factory;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class NotificadorFactorySpringTest {

    @Autowired
    private NotificadorFactory notificadorFactory;

    @Test
    void todoTipoDeNotificacaoDeveTerUmNotificadorRegistrado() {
        for (TipoNotificacao tipo : TipoNotificacao.values()) {
            assertThat(notificadorFactory.criarNotificador(tipo))
                    .as("notificador para o tipo %s", tipo)
                    .isNotNull();
        }
    }
}
