package com.design.pattenrs.adrianorabello.prototype.antes.application;

import com.design.pattenrs.adrianorabello.prototype.antes.domain.PacoteCruzeiro;
import com.design.pattenrs.adrianorabello.prototype.antes.domain.PacoteDeViagem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CatalogoDePacotes {

    private final Map<String, PacoteDeViagem> modelos = new HashMap<>();

    public void registrar(PacoteDeViagem modelo) {
        modelos.put(modelo.getNome(), modelo);
    }

    public PacoteDeViagem criarProposta(String nomeDoModelo, String cliente) {
        PacoteDeViagem modelo = modelos.get(nomeDoModelo);
        if (modelo == null) {
            throw new IllegalArgumentException("Modelo não encontrado: " + nomeDoModelo);
        }
        PacoteDeViagem proposta = copiar(modelo);
        proposta.setCliente(cliente);
        return proposta;
    }

    public PacoteDeViagem modelo(String nome) {
        return modelos.get(nome);
    }

    /**
     * DOR: o catálogo precisa conhecer TODAS as subclasses e TODOS os campos.
     * Novo tipo de pacote = mais um instanceof aqui. Campo novo = lembrar de copiar aqui.
     */
    private PacoteDeViagem copiar(PacoteDeViagem modelo) {
        PacoteDeViagem copia;
        if (modelo instanceof PacoteCruzeiro cruzeiro) {
            PacoteCruzeiro copiaCruzeiro = new PacoteCruzeiro();
            copiaCruzeiro.setCabine(cruzeiro.getCabine());
            copia = copiaCruzeiro;
        } else {
            copia = new PacoteDeViagem();
        }
        copia.setNome(modelo.getNome());
        copia.setDestino(modelo.getDestino());
        copia.setNoites(modelo.getNoites());
        copia.setDiaria(modelo.getDiaria());
        copia.setHospedagem(modelo.getHospedagem());
        // DOR: esquecer este "new ArrayList" faz proposta e modelo compartilharem a mesma lista.
        copia.setPasseios(new ArrayList<>(modelo.getPasseios()));
        copia.setCliente(modelo.getCliente());
        return copia;
    }
}
