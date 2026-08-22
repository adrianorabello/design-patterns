package com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.auditoria;

import com.design.pattenrs.adrianorabello.observer.antes.pedido.dominio.modelo.Pedido;

public class AuditoriaService {

    public void registrar(Pedido pedido) {
        System.out.println("Registrando auditoria do pagamento do pedido " + pedido.id()
                + " no valor de " + pedido.valorTotal());
    }

}
