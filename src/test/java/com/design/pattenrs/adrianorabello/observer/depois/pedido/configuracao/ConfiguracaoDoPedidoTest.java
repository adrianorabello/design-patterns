package com.design.pattenrs.adrianorabello.observer.depois.pedido.configuracao;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.aplicacao.PedidoApplicationService;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo.Pedido;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo.StatusPedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * O fluxo completo, com os quatro observadores de verdade registrados.
 * É o teste que dá confiança de que a composição está de pé.
 */
class ConfiguracaoDoPedidoTest {

    @Test
    void devePagarOPedidoComTodosOsObservadoresRegistrados() {

        PedidoApplicationService pedidoApplicationService =
                ConfiguracaoDoPedido.pedidoApplicationService();

        Pedido pedido = new Pedido("PED-1", "Adriano", new BigDecimal("250.00"));

        pedidoApplicationService.pagarPedido(pedido);

        assertEquals(StatusPedido.PAGO, pedido.status());
    }

}
