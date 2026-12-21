package com.design.pattenrs.adrianorabello.prototype.depois.application;

import com.design.pattenrs.adrianorabello.prototype.depois.domain.PacoteDeViagem;

import java.util.HashMap;
import java.util.Map;

/**
 * Papel no padrão: Prototype Registry (gerenciador de protótipos).
 * Guarda os modelos e entrega CLONES. Não conhece nenhuma subclasse de PacoteDeViagem.
 */
public class CatalogoDePacotes {

    private final Map<String, PacoteDeViagem> modelos = new HashMap<>();

    public void registrar(PacoteDeViagem modelo) {
        // Guarda um clone para que ninguém altere o protótipo por fora depois de registrá-lo.
        modelos.put(modelo.nome(), modelo.clonar());
    }

    public PacoteDeViagem criarProposta(String nomeDoModelo, String cliente) {
        PacoteDeViagem modelo = modelos.get(nomeDoModelo);
        if (modelo == null) {
            throw new IllegalArgumentException("Modelo não encontrado: " + nomeDoModelo);
        }
        // Polimorfismo: cada protótipo se copia do jeito certo. Aqui não existe nenhum instanceof.
        PacoteDeViagem proposta = modelo.clonar();
        proposta.definirCliente(cliente);
        return proposta;
    }

    public PacoteDeViagem modelo(String nome) {
        PacoteDeViagem modelo = modelos.get(nome);
        return modelo == null ? null : modelo.clonar();
    }
}
