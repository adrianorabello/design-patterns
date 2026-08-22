package com.design.pattenrs.adrianorabello.observer.depois.pedido.aplicacao;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPago;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoPublisher;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo.Pedido;

public class PedidoApplicationService {

    private final PedidoPagoPublisher publisher;

    public PedidoApplicationService(PedidoPagoPublisher publisher) {
        this.publisher = publisher;
    }

    public void pagarPedido(Pedido pedido) {

        pedido.pagar();

        publisher.publicar(PedidoPago.de(pedido));

        // Métricas, nota fiscal, integração com o ERP... nada disso entra aqui.
        // Um novo interessado se registra no publisher, e esta classe,
        // o construtor e os testes continuam exatamente como estão.
    }

}
