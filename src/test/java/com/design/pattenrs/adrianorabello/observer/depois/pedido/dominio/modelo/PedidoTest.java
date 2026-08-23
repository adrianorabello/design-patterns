package com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Idêntico ao do "antes", de propósito: o domínio não mudou.
 * O Observer resolveu um problema de desenho, não de regra de negócio.
 */
class PedidoTest {

    @Test
    void deveMarcarPedidoComoPago() {

        Pedido pedido = criarPedido();

        pedido.pagar();

        assertEquals(StatusPedido.PAGO, pedido.status());
    }

    @Test
    void naoDevePermitirPagarPedidoDuasVezes() {

        Pedido pedido = criarPedido();

        pedido.pagar();

        IllegalStateException excecao = assertThrows(IllegalStateException.class, pedido::pagar);

        assertEquals("O pedido já está pago", excecao.getMessage());
    }

    private Pedido criarPedido() {
        return new Pedido("PED-1", "Adriano", new BigDecimal("250.00"));
    }

}
