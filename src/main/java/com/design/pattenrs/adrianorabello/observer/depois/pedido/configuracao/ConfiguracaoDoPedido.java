package com.design.pattenrs.adrianorabello.observer.depois.pedido.configuracao;

import com.design.pattenrs.adrianorabello.observer.depois.pedido.aplicacao.PedidoApplicationService;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento.PedidoPagoPublisher;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.auditoria.AuditoriaObserver;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.estoque.EstoqueObserver;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.notafiscal.NotaFiscalObserver;
import com.design.pattenrs.adrianorabello.observer.depois.pedido.infraestrutura.notificacao.NotificacaoObserver;

/**
 * A composição: o único ponto do sistema que sabe quem reage ao pagamento.
 *
 * <p>Este é o arquivo que muda quando o negócio ganha uma consequência nova —
 * uma linha, num lugar que não tem regra de negócio nenhuma. Num projeto Spring,
 * o papel desta classe é o da {@code @Configuration} (ou do próprio scan de beans).
 */
public class ConfiguracaoDoPedido {

    public static PedidoApplicationService pedidoApplicationService() {

        PedidoPagoPublisher publisher = new PedidoPagoPublisher();

        publisher.registrar(new NotificacaoObserver());
        publisher.registrar(new EstoqueObserver());
        publisher.registrar(new AuditoriaObserver());
        publisher.registrar(new NotaFiscalObserver());

        return new PedidoApplicationService(publisher);
    }

}
