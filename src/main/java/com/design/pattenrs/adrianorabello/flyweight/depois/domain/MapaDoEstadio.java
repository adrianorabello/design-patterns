package com.design.pattenrs.adrianorabello.flyweight.depois.domain;

import com.design.pattenrs.adrianorabello.flyweight.depois.infra.ArmazenamentoDeImagens;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Papel no padrão: Client. Mesma API pública do antes; por dentro, usa a fábrica de flyweights. */
public class MapaDoEstadio {

    private final FabricaDeSetores fabrica;
    private final List<Assento> assentos = new ArrayList<>();

    public MapaDoEstadio(ArmazenamentoDeImagens armazenamento) {
        this.fabrica = new FabricaDeSetores(armazenamento);
    }

    public void adicionarFileira(String nomeDoSetor, BigDecimal preco, String cor, String fila, int quantidade) {
        // Um único Setor (flyweight) para a fileira inteira, e para todas as outras do mesmo setor.
        Setor setor = fabrica.obter(nomeDoSetor, preco, cor);
        for (int numero = 1; numero <= quantidade; numero++) {
            assentos.add(new Assento(fila, numero, setor));
        }
    }

    public BigDecimal reservar(String fila, int numero) {
        Assento assento = buscar(fila, numero);
        assento.ocupar();
        return assento.setor().preco();
    }

    public List<String> desenhar(String fila) {
        return assentos.stream().filter(a -> a.fila().equals(fila)).map(Assento::desenhar).toList();
    }

    public int quantidadeDeAssentos() {
        return assentos.size();
    }

    /** Conta a memória de imagem dos flyweights, não dos assentos: cada imagem existe uma vez. */
    public long bytesDeImagemEmMemoria() {
        return fabrica.setoresCriados().stream().mapToLong(Setor::tamanhoDaImagem).sum();
    }

    private Assento buscar(String fila, int numero) {
        return assentos.stream()
                .filter(a -> a.fila().equals(fila) && a.numero() == numero)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Assento inexistente: " + fila + "-" + numero));
    }
}
