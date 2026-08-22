package com.design.pattenrs.adrianorabello.observer.depois.pedido.aplicacao;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPago;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoPublisher;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo.Pedido;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo.StatusPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PedidoApplicationServiceTest {

    // Um mock só. E ele não vai crescer: nota fiscal, métricas e ERP
    // não aparecem aqui, porque esta classe não conhece nenhum deles.
    @Mock
    PedidoPagoPublisher publisher;

    @InjectMocks
    PedidoApplicationService pedidoApplicationService;

    Pedido pedido;

    @BeforeEach
    void criarPedido() {
        pedido = new Pedido("PED-1", "Adriano", new BigDecimal("250.00"));
    }

    @Test
    void devePagarOPedido() {

        pedidoApplicationService.pagarPedido(pedido);

        assertEquals(StatusPedido.PAGO, pedido.status());
    }

    @Test
    void deveAnunciarQueOPedidoFoiPago() {

        pedidoApplicationService.pagarPedido(pedido);

        verify(publisher)
                .publicar(any(PedidoPago.class));
    }

    @Test
    void deveAnunciarOFatoComOsDadosDoPedido() {

        pedidoApplicationService.pagarPedido(pedido);

        PedidoPago evento = eventoPublicado();

        assertEquals("PED-1", evento.pedidoId());
        assertEquals("Adriano", evento.cliente());
        assertEquals(new BigDecimal("250.00"), evento.valorTotal());
    }

    private PedidoPago eventoPublicado() {
        ArgumentCaptor<PedidoPago> captor = ArgumentCaptor.forClass(PedidoPago.class);
        verify(publisher).publicar(captor.capture());
        return captor.getValue();
    }

}
