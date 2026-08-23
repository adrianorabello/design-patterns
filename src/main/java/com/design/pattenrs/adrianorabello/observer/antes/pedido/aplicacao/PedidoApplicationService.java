package com.design.pattenrs.adrianorabello.observer.antes.pedido.aplicacao;

import com.design.pattenrs.adrianorabello.observer.antes.pedido.dominio.modelo.Pedido;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.auditoria.AuditoriaService;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.estoque.EstoqueService;
import com.design.pattenrs.adrianorabello.observer.antes.pedido.infraestrutura.notificacao.NotificacaoService;

public class PedidoApplicationService {

    private final NotificacaoService notificacaoService;
    private final EstoqueService estoqueService;
    private final AuditoriaService auditoriaService;

    public PedidoApplicationService(NotificacaoService notificacaoService,
                                    EstoqueService estoqueService,
                                    AuditoriaService auditoriaService) {
        this.notificacaoService = notificacaoService;
        this.estoqueService = estoqueService;
        this.auditoriaService = auditoriaService;
    }

    public void pagarPedido(Pedido pedido) {

        pedido.pagar();

        notificacaoService.enviar(pedido);

        estoqueService.atualizar(pedido);

        auditoriaService.registrar(pedido);

        // Cada nova consequência do pagamento (métricas, nota fiscal, integração com o ERP...)
        // entra aqui, exigindo alterar esta classe, o construtor e os testes.
    }

}
