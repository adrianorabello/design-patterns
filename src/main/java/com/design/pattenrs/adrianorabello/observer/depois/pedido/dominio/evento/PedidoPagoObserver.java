package com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento;

/**
 * O contrato de quem se interessa pelo pagamento.
 *
 * <p>É este tipo que quebra o acoplamento: o pedido conhece esta interface,
 * e não a notificação, o estoque ou a auditoria.
 */
@FunctionalInterface
public interface PedidoPagoObserver {

    void aoPagar(PedidoPago evento);

}
