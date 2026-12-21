package com.design.pattenrs.adrianorabello.mediator.depois.torre;

import com.design.pattenrs.adrianorabello.mediator.depois.domain.Aeronave;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Papel no padrão: ConcreteMediator.
 * Concentra TODA a regra de coordenação: pista ocupada, filas, prioridade de pouso.
 */
public class TorreDePistaUnica implements TorreDeControle {

    private Aeronave naPista;
    private final Deque<Aeronave> filaDePouso = new ArrayDeque<>();
    private final Deque<Aeronave> filaDeDecolagem = new ArrayDeque<>();
    private final List<String> comunicacoes = new ArrayList<>();

    @Override
    public void solicitarPouso(Aeronave aeronave) {
        if (naPista == null) {
            autorizarPouso(aeronave);
        } else {
            filaDePouso.add(aeronave);
            aeronave.aguardarPouso();
            comunicacoes.add(aeronave.prefixo() + " aguardando para pousar");
        }
    }

    @Override
    public void solicitarDecolagem(Aeronave aeronave) {
        if (naPista == null) {
            autorizarDecolagem(aeronave);
        } else {
            filaDeDecolagem.add(aeronave);
            aeronave.aguardarDecolagem();
            comunicacoes.add(aeronave.prefixo() + " aguardando para decolar");
        }
    }

    @Override
    public void pistaLiberada(Aeronave aeronave) {
        if (naPista != aeronave) {
            throw new IllegalStateException(aeronave.prefixo() + " não estava na pista");
        }
        naPista = null;
        // A regra de prioridade mora AQUI: pousos primeiro, depois decolagens, cada fila por ordem de chegada.
        if (!filaDePouso.isEmpty()) {
            autorizarPouso(filaDePouso.poll());
        } else if (!filaDeDecolagem.isEmpty()) {
            autorizarDecolagem(filaDeDecolagem.poll());
        }
    }

    private void autorizarPouso(Aeronave aeronave) {
        naPista = aeronave;
        aeronave.autorizarPouso();
        comunicacoes.add(aeronave.prefixo() + " autorizada a pousar");
    }

    private void autorizarDecolagem(Aeronave aeronave) {
        naPista = aeronave;
        aeronave.autorizarDecolagem();
        comunicacoes.add(aeronave.prefixo() + " autorizada a decolar");
    }

    public List<String> comunicacoes() {
        return List.copyOf(comunicacoes);
    }
}
