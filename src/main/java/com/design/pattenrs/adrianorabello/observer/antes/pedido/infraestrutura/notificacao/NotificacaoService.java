package com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.notificacao;

import com.design.pattenrs.adrianorabello.observer.antes.pedido.dominio.modelo.Pedido;

public class NotificacaoService {

    public void enviar(Pedido pedido) {
        System.out.println("Enviando notificação de pagamento para o cliente " + pedido.cliente()
                + " referente ao pedido " + pedido.id());
    }

}
