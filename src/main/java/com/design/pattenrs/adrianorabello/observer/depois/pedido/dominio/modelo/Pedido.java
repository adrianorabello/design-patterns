package com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.modelo;

import java.math.BigDecimal;

public class Pedido {

    private final String id;
    private final String cliente;
    private final BigDecimal valorTotal;
    private StatusPedido status;

    public Pedido(String id, String cliente, BigDecimal valorTotal) {
        this.id = id;
        this.cliente = cliente;
        this.valorTotal = valorTotal;
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        validarPedido();
    }

    private void validarPedido() {
        if (id == null || cliente == null || valorTotal == null) {
            throw new IllegalArgumentException("Pedido inválido: id, cliente e valor total são obrigatórios");
        }
    }

    public void pagar() {

        if (status == StatusPedido.PAGO) {
            throw new IllegalStateException(
                    "O pedido já está pago"
            );
        }

        this.status = StatusPedido.PAGO;
    }

    public String id() {
        return id;
    }

    public String cliente() {
        return cliente;
    }

    public BigDecimal valorTotal() {
        return valorTotal;
    }

    public StatusPedido status() {
        return status;
    }

}
