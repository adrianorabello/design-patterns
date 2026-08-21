package com.design.pattenrs.adrianorabello.factory.antes;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

/**
 * O teste do "antes" — ele passa, e é exatamente esse o problema.
 *
 * <p>Para testar o service é preciso interceptar o operador {@code new} com
 * {@link Mockito#mockConstruction}. Precisar desse recurso já é o sintoma: o teste
 * afirma <b>que o service chamou {@code new}</b>, um detalhe de implementação.
 * Trocar a instanciação por um cache, um bean ou uma factory quebra o teste sem
 * que o comportamento observável mude.
 *
 * <p>Compare com {@code NotificadorServiceTest} no pacote refatorado: lá é um
 * {@code Mockito.mock(Notificador.class)} comum, e o teste passa a falar de
 * comportamento em vez de construção.
 */
class NotificadorServiceAntesTest {

    private final NotificadorService underTest = new NotificadorService();

    @Test
    void deveraEnviarNotificacaoPorEmail() {

        try (MockedConstruction<NotificadorEmail> mocked =
                     Mockito.mockConstruction(NotificadorEmail.class)) {

            underTest.notificar(TipoNotificacao.EMAIL, "Ola mundo");

            Assertions.assertEquals(1, mocked.constructed().size());
            Mockito.verify(mocked.constructed().get(0)).enviarNotificacaoEmail("Ola mundo");
        }
    }

    @Test
    void deveraEnviarNotificacaoPorSMS() {

        try (MockedConstruction<NotificadorSMS> mocked =
                     Mockito.mockConstruction(NotificadorSMS.class)) {

            underTest.notificar(TipoNotificacao.SMS, "Ola mundo");

            Assertions.assertEquals(1, mocked.constructed().size());
            Mockito.verify(mocked.constructed().get(0)).enviarNotificacaoSMS("Ola mundo");
        }
    }
}
