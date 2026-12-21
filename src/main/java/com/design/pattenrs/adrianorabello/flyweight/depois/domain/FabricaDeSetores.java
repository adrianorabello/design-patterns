package com.design.pattenrs.adrianorabello.flyweight.depois.domain;

import com.design.pattenrs.adrianorabello.flyweight.depois.infra.ArmazenamentoDeImagens;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Papel no padrão: FlyweightFactory.
 * Garante UMA instância de Setor por nome: a imagem é lida uma vez e reaproveitada por todos.
 */
public class FabricaDeSetores {

    private final ArmazenamentoDeImagens armazenamento;
    private final Map<String, Setor> cache = new HashMap<>();

    public FabricaDeSetores(ArmazenamentoDeImagens armazenamento) {
        this.armazenamento = armazenamento;
    }

    public Setor obter(String nome, BigDecimal preco, String cor) {
        // computeIfAbsent: só cria (e só lê a imagem) na PRIMEIRA vez que o setor é pedido.
        return cache.computeIfAbsent(nome, n -> new Setor(n, preco, cor, armazenamento.carregarVisao(n)));
    }

    public Collection<Setor> setoresCriados() {
        return cache.values();
    }
}
