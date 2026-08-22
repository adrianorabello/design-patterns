package com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.estoque;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPago;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoObserver;

public class EstoqueObserver implements PedidoPagoObserver {

    @Override
    public void aoPagar(PedidoPago evento) {
        System.out.println("Reservando o estoque dos itens do pedido " + evento.pedidoId());
    }

}
