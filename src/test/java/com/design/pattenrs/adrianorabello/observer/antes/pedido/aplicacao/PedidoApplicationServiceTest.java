package com.design.pattenrs.adrianorabello.observer.antes.pedido.aplicacao;

import com.design.pattenrs.adrianorabello.observer.antes.pedido.dominio.modelo.Pedido;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.dominio.modelo.StatusPedido;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.auditoria.AuditoriaService;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.estoque.EstoqueService;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.notificacao.NotificacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PedidoApplicationServiceTest {

    @Mock
    NotificacaoService notificacaoService;

    @Mock
    EstoqueService estoqueService;

    @Mock
    AuditoriaService auditoriaService;

    @InjectMocks
    PedidoApplicationService pedidoApplicationService;

    Pedido pedido;

    @BeforeEach
    void criarPedido() {
        pedido = new Pedido("PED-1", "Adriano", new BigDecimal("250.00"));
    }

    @Test
    void deveEnviarNotificacaoAoPagarPedido() {

        pedidoApplicationService.pagarPedido(pedido);

        verify(notificacaoService)
                .enviar(pedido);
    }

    @Test
    void deveAtualizarEstoqueAoPagarPedido() {

        pedidoApplicationService.pagarPedido(pedido);

        verify(estoqueService)
                .atualizar(pedido);
    }

    @Test
    void deveRegistrarAuditoriaAoPagarPedido() {

        pedidoApplicationService.pagarPedido(pedido);

        verify(auditoriaService)
                .registrar(pedido);
    }

    @Test
    void deveChamarTodasAsDependenciasAoPagarPedido() {

        pedidoApplicationService.pagarPedido(pedido);

        assertEquals(StatusPedido.PAGO, pedido.status());

        // O teste precisa conhecer, uma a uma, todas as dependências da implementação.
        verify(notificacaoService).enviar(pedido);
        verify(estoqueService).atualizar(pedido);
        verify(auditoriaService).registrar(pedido);
    }

}
