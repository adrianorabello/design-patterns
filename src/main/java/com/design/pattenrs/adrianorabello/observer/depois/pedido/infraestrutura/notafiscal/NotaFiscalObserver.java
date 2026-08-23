package com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.notafiscal;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPago;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoObserver;

/**
 * A demanda que chegou depois: "quando o pedido for pago, emite a nota fiscal".
 *
 * <p>No "antes", isso custava abrir o método, o construtor, todo mundo que
 * instanciava a classe e a classe de teste. Aqui custou este arquivo e uma
 * linha de registro na composição.
 */
public class NotaFiscalObserver implements PedidoPagoObserver {

    @Override
    public void aoPagar(PedidoPago evento) {
        System.out.println("Emitindo nota fiscal do pedido " + evento.pedidoId()
                + " para o cliente " + evento.cliente());
    }

}
