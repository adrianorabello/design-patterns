package com.design.pattenrs.adrianorabello.command.depois.application;

import com.design.pattenrs.adrianorabello.command.depois.comando.Comando;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Papel no padrão: Invoker.
 * Não conhece nenhum dispositivo nem nenhuma ação concreta: só executa Comandos e guarda o histórico.
 */
public class CentralDeAutomacao {

    private final Deque<Comando> historico = new ArrayDeque<>();

    public void executar(Comando comando) {
        comando.executar();      // se falhar (valor inválido), a exceção sobe e nada entra no histórico
        historico.push(comando);
    }

    public void desfazer() {
        if (historico.isEmpty()) {
            throw new IllegalStateException("Nada para desfazer");
        }
        historico.pop().desfazer(); // o próprio comando sabe se reverter: não existe "switch espelho"
    }

    public int tamanhoDoHistorico() {
        return historico.size();
    }
}
