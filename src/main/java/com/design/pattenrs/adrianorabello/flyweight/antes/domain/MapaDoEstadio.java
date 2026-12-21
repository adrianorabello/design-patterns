package com.design.pattenrs.adrianorabello.flyweight.antes.domain;

import com.design.pattenrs.adrianorabello.flyweight.antes.infra.ArmazenamentoDeImagens;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MapaDoEstadio {

    private final ArmazenamentoDeImagens armazenamento;
    private final List<Assento> assentos = new ArrayList<>();

    public MapaDoEstadio(ArmazenamentoDeImagens armazenamento) {
        this.armazenamento = armazenamento;
    }

    public void adicionarFileira(String setor, BigDecimal preco, String cor, String fila, int quantidade) {
        for (int numero = 1; numero <= quantidade; numero++) {
            // DOR: uma leitura de imagem POR ASSENTO. 40 mil assentos = 40 mil leituras e cópias.
            byte[] imagem = armazenamento.carregarVisao(setor);
            assentos.add(new Assento(fila, numero, setor, preco, cor, imagem));
        }
    }

    public BigDecimal reservar(String fila, int numero) {
        Assento assento = buscar(fila, numero);
        assento.ocupar();
        return assento.preco();
    }

    public List<String> desenhar(String fila) {
        return assentos.stream().filter(a -> a.fila().equals(fila)).map(Assento::desenhar).toList();
    }

    public int quantidadeDeAssentos() {
        return assentos.size();
    }

    public long bytesDeImagemEmMemoria() {
        return assentos.stream().mapToLong(Assento::tamanhoDaImagem).sum();
    }

    private Assento buscar(String fila, int numero) {
        return assentos.stream()
                .filter(a -> a.fila().equals(fila) && a.numero() == numero)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Assento inexistente: " + fila + "-" + numero));
    }
}
