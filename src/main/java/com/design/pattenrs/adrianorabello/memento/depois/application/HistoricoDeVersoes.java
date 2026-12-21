package com.design.pattenrs.adrianorabello.memento.depois.application;

import com.design.pattenrs.adrianorabello.memento.depois.domain.ConfiguracaoDoCarro;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Papel no padrão: Caretaker.
 * Guarda mementos por nome e os devolve ao Originator. NUNCA lê o conteúdo:
 * por isso a nova demanda (rodas) não mudou nada nesta classe.
 */
public class HistoricoDeVersoes {

    private final ConfiguracaoDoCarro configuracao;
    private final Map<String, ConfiguracaoDoCarro.Memento> versoes = new LinkedHashMap<>();

    public HistoricoDeVersoes(ConfiguracaoDoCarro configuracao) {
        this.configuracao = configuracao;
    }

    public void salvar(String nome) {
        versoes.put(nome, configuracao.salvar()); // pede o snapshot ao dono do estado
    }

    public void restaurar(String nome) {
        ConfiguracaoDoCarro.Memento memento = versoes.get(nome);
        if (memento == null) {
            throw new IllegalArgumentException("Versão não encontrada: " + nome);
        }
        configuracao.restaurar(memento);         // devolve o snapshot ao dono do estado
    }

    public Set<String> nomesDasVersoes() {
        return versoes.keySet();
    }
}
