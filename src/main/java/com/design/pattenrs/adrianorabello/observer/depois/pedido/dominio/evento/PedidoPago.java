package com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo.Pedido;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * O fato de negócio, agora explícito no código.
 *
 * <p>No "antes" ele não existia: era uma sequência de chamadas de infraestrutura.
 * Repare que o evento carrega os dados do que aconteceu, e não o pedido — quem
 * reage descreve uma consequência do pagamento, não continua mexendo no pedido.
 */
public record PedidoPago(String pedidoId,
                         String cliente,
                         BigDecimal valorTotal,
                         Instant ocorridoEm) {

    public static PedidoPago de(Pedido pedido) {
        return new PedidoPago(
                pedido.id(),
                pedido.cliente(),
                pedido.valorTotal(),
                Instant.now()
        );
    }

}
