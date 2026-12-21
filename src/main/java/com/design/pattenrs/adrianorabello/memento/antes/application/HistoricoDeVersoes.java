package com.design.pattenrs.adrianorabello.memento.antes.application;

import com.design.pattenrs.adrianorabello.memento.antes.domain.ConfiguracaoDoCarro;
import com.design.pattenrs.adrianorabello.memento.antes.domain.Opcional;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Versão "sem padrão": o histórico lê e escreve o estado da configuração por fora.
 */
public class HistoricoDeVersoes {

    private final ConfiguracaoDoCarro configuracao;
    private final Map<String, CopiaDaConfiguracao> versoes = new LinkedHashMap<>();

    public HistoricoDeVersoes(ConfiguracaoDoCarro configuracao) {
        this.configuracao = configuracao;
    }

    public void salvar(String nome) {
        // DOR: o histórico precisa saber quais são os campos e que a lista precisa de cópia profunda.
        Set<Opcional> copiaDosOpcionais = configuracao.getOpcionais().isEmpty()
                ? EnumSet.noneOf(Opcional.class)
                : EnumSet.copyOf(configuracao.getOpcionais());
        versoes.put(nome, new CopiaDaConfiguracao(configuracao.getCor(), configuracao.getMotor(), copiaDosOpcionais));
    }

    public void restaurar(String nome) {
        CopiaDaConfiguracao copia = versoes.get(nome);
        if (copia == null) {
            throw new IllegalArgumentException("Versão não encontrada: " + nome);
        }
        // DOR: restaura via setters, passando por cima das regras de negócio.
        configuracao.setCor(copia.cor());
        configuracao.setMotor(copia.motor());
        Set<Opcional> restaurados = EnumSet.noneOf(Opcional.class);
        restaurados.addAll(copia.opcionais());
        configuracao.setOpcionais(restaurados);
    }

    public Set<String> nomesDasVersoes() {
        return versoes.keySet();
    }
}
