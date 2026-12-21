package com.design.pattenrs.adrianorabello.decorator.depois.tarifa.adicional;

import com.design.pattenrs.adrianorabello.decorator.depois.tarifa.Tarifa;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Papel no padrão: Decorator.
 * É uma Tarifa (mesma interface) que TEM uma Tarifa (a envolvida) e delega para ela.
 */
public abstract class AdicionalDeTarifa implements Tarifa {

    // Referência para o componente envolvido: pode ser a TarifaBase ou outro decorador.
    protected final Tarifa envolvida;

    protected AdicionalDeTarifa(Tarifa envolvida) {
        this.envolvida = Objects.requireNonNull(envolvida, "Tarifa envolvida é obrigatória");
    }

    /** Itens de quem está dentro + o item deste decorador, preservando a ordem da pilha. */
    @Override
    public List<String> itensDoRecibo() {
        List<String> itens = new ArrayList<>(envolvida.itensDoRecibo());
        itens.add(descricao());
        return itens;
    }

    protected abstract String descricao();
}
