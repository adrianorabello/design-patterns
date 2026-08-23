package com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.auditoria;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPago;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoObserver;

public class AuditoriaObserver implements PedidoPagoObserver {

    @Override
    public void aoPagar(PedidoPago evento) {
        System.out.println("Registrando auditoria do pagamento do pedido " + evento.pedidoId()
                + " no valor de " + evento.valorTotal()
                + " ocorrido em " + evento.ocorridoEm());
    }

}
