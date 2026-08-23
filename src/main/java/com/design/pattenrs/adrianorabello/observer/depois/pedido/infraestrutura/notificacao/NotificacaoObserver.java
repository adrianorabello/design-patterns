package com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.notificacao;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPago;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoObserver;

public class NotificacaoObserver implements PedidoPagoObserver {

    @Override
    public void aoPagar(PedidoPago evento) {
        System.out.println("Enviando notificação de pagamento para o cliente " + evento.cliente()
                + " referente ao pedido " + evento.pedidoId());
    }

}
