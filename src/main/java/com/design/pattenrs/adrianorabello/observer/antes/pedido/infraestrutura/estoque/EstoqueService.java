package com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.estoque;

import com.design.pattenrs.adrianorabello.observer.antes.pedido.dominio.modelo.Pedido;

public class EstoqueService {

    public void atualizar(Pedido pedido) {
        System.out.println("Reservando o estoque dos itens do pedido " + pedido.id());
    }

}
