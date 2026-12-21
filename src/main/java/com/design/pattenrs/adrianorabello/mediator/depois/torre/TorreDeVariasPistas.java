package com.design.pattenrs.adrianorabello.mediator.depois.torre;

import com.design.pattenrs.adrianorabello.mediator.depois.domain.Aeronave;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Papel no padrão: ConcreteMediator.
 * NOVA DEMANDA: segunda pista. Só a regra de coordenação mudou, por isso só o mediador é novo.
 * A classe Aeronave é exatamente a mesma.
 */
public class TorreDeVariasPistas implements TorreDeControle {

    private final int pistas;
    private final Set<Aeronave> naPista = new HashSet<>();
    private final Deque<Aeronave> filaDePouso = new ArrayDeque<>();
    private final Deque<Aeronave> filaDeDecolagem = new ArrayDeque<>();
    private final List<String> comunicacoes = new ArrayList<>();

    public TorreDeVariasPistas(int pistas) {
        if (pistas < 1) {
            throw new IllegalArgumentException("O aeroporto precisa de pelo menos uma pista");
        }
        this.pistas = pistas;
    }

    @Override
    public void solicitarPouso(Aeronave aeronave) {
        if (temPistaLivre()) {
            autorizarPouso(aeronave);
        } else {
            filaDePouso.add(aeronave);
            aeronave.aguardarPouso();
            comunicacoes.add(aeronave.prefixo() + " aguardando para pousar");
        }
    }

    @Override
    public void solicitarDecolagem(Aeronave aeronave) {
        if (temPistaLivre()) {
            autorizarDecolagem(aeronave);
        } else {
            filaDeDecolagem.add(aeronave);
            aeronave.aguardarDecolagem();
            comunicacoes.add(aeronave.prefixo() + " aguardando para decolar");
        }
    }

    @Override
    public void pistaLiberada(Aeronave aeronave) {
        if (!naPista.remove(aeronave)) {
            throw new IllegalStateException(aeronave.prefixo() + " não estava na pista");
        }
        if (!filaDePouso.isEmpty()) {
            autorizarPouso(filaDePouso.poll());
        } else if (!filaDeDecolagem.isEmpty()) {
            autorizarDecolagem(filaDeDecolagem.poll());
        }
    }

    private boolean temPistaLivre() {
        return naPista.size() < pistas;
    }

    private void autorizarPouso(Aeronave aeronave) {
        naPista.add(aeronave);
        aeronave.autorizarPouso();
        comunicacoes.add(aeronave.prefixo() + " autorizada a pousar");
    }

    private void autorizarDecolagem(Aeronave aeronave) {
        naPista.add(aeronave);
        aeronave.autorizarDecolagem();
        comunicacoes.add(aeronave.prefixo() + " autorizada a decolar");
    }

    public List<String> comunicacoes() {
        return List.copyOf(comunicacoes);
    }
}
