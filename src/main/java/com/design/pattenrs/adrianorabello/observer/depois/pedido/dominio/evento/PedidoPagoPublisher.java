package com.design.pattenrs.adrianorabello.observer.depois.pedido.dominio.evento;

import java.util.ArrayList;
import java.util.List;

/**
 * O "subject" do padrão: guarda quem se inscreveu e anuncia o fato.
 *
 * <p>Ele não sabe o que cada observador faz, nem quantos existem. Um novo
 * interessado se registra aqui, e nenhuma classe existente precisa mudar.
 */
public class PedidoPagoPublisher {

    private final List<PedidoPagoObserver> observadores = new ArrayList<>();

    public void registrar(PedidoPagoObserver observador) {
        observadores.add(observador);
    }

    public void publicar(PedidoPago evento) {
        observadores.forEach(observador -> notificar(observador, evento));
    }

    private void notificar(PedidoPagoObserver observador, PedidoPago evento) {
        try {
            observador.aoPagar(evento);
        } catch (RuntimeException falha) {
            // Isolamento de falha: o pedido já foi pago, o dinheiro já entrou.
            // Uma consequência secundária que quebra não pode derrubar o efeito principal.
            System.err.println("O observador " + observador.getClass().getSimpleName()
                    + " falhou ao reagir ao pagamento do pedido " + evento.pedidoId()
                    + ": " + falha.getMessage());
        }
    }

}
