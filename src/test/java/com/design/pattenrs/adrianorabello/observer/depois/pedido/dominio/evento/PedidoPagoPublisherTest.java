package com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PedidoPagoPublisherTest {

    PedidoPagoPublisher publisher;
    List<String> reacoes;

    @BeforeEach
    void preparar() {
        publisher = new PedidoPagoPublisher();
        reacoes = new ArrayList<>();
    }

    @Test
    void deveNotificarTodosOsObservadoresRegistrados() {

        publisher.registrar(evento -> reacoes.add("notificacao"));
        publisher.registrar(evento -> reacoes.add("estoque"));
        publisher.registrar(evento -> reacoes.add("auditoria"));

        publisher.publicar(pedidoPago());

        assertEquals(List.of("notificacao", "estoque", "auditoria"), reacoes);
    }

    @Test
    void deveEntregarOFatoParaQuemSeInscreveu() {

        List<PedidoPago> recebidos = new ArrayList<>();
        publisher.registrar(recebidos::add);

        publisher.publicar(pedidoPago());

        assertEquals(1, recebidos.size());
        assertEquals("PED-1", recebidos.getFirst().pedidoId());
        assertEquals("Adriano", recebidos.getFirst().cliente());
    }

    @Test
    void devePublicarSemObservadoresRegistrados() {

        assertDoesNotThrow(() -> publisher.publicar(pedidoPago()));
    }

    @Test
    void observadorQueFalhaNaoImpedeOsDemais() {

        publisher.registrar(evento -> {
            throw new IllegalStateException("auditoria fora do ar");
        });
        publisher.registrar(evento -> reacoes.add("estoque"));

        publisher.publicar(pedidoPago());

        assertEquals(List.of("estoque"), reacoes);
    }

    @Test
    void observadorQueFalhaNaoDerrubaOFluxoPrincipal() {

        publisher.registrar(evento -> {
            throw new IllegalStateException("auditoria fora do ar");
        });

        // O pedido já foi pago. A falha de uma consequência secundária
        // não pode voltar como exceção para quem publicou o fato.
        assertDoesNotThrow(() -> publisher.publicar(pedidoPago()));
    }

    @Test
    void deveNotificarUmObservadorRegistradoDepoisDoPrimeiroEvento() {

        publisher.registrar(evento -> reacoes.add("estoque"));
        publisher.publicar(pedidoPago());

        publisher.registrar(evento -> reacoes.add("nota-fiscal"));
        publisher.publicar(pedidoPago());

        assertEquals(List.of("estoque", "estoque", "nota-fiscal"), reacoes);
    }

    private PedidoPago pedidoPago() {
        return new PedidoPago("PED-1", "Adriano", new BigDecimal("250.00"), Instant.now());
    }

}
