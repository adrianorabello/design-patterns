package com.design.pattenrs.adrianorabello.command.antes.application;

import com.design.pattenrs.adrianorabello.command.antes.dispositivo.ArCondicionado;
import com.design.pattenrs.adrianorabello.command.antes.dispositivo.Lampada;
import com.design.pattenrs.adrianorabello.command.antes.dispositivo.Persiana;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Versão "sem padrão": a ação é uma String, e a central sabe executar E desfazer cada uma delas.
 */
public class CentralDeAutomacao {

    private final Map<String, Lampada> lampadas = new HashMap<>();
    private final Map<String, ArCondicionado> ares = new HashMap<>();
    private final Map<String, Persiana> persianas = new HashMap<>();

    /** O que foi feito, para conseguir desfazer depois. */
    private record AcaoExecutada(String acao, String local, Integer valorAnterior) {
    }

    private final Deque<AcaoExecutada> historico = new ArrayDeque<>();

    public void instalar(Lampada lampada) { lampadas.put(lampada.local(), lampada); }
    public void instalar(ArCondicionado ar) { ares.put(ar.local(), ar); }
    public void instalar(Persiana persiana) { persianas.put(persiana.local(), persiana); }

    public void executar(String acao, String local) {
        executar(acao, local, null);
    }

    public void executar(String acao, String local, Integer valor) {
        Integer anterior = null;
        // DOR: switch 1 de 2. Cada ação nova precisa de um case aqui...
        switch (acao) {
            case "LUZ_LIGAR" -> lampadas.get(local).ligar();
            case "LUZ_DESLIGAR" -> lampadas.get(local).desligar();
            case "LUZ_BRILHO" -> {
                anterior = lampadas.get(local).brilho();
                lampadas.get(local).ajustarBrilho(valor);
            }
            case "AR_LIGAR" -> ares.get(local).ligar();
            case "AR_DESLIGAR" -> ares.get(local).desligar();
            case "AR_TEMPERATURA" -> {
                anterior = ares.get(local).temperatura();
                ares.get(local).ajustarTemperatura(valor);
            }
            case "PERSIANA_POSICAO" -> {
                anterior = persianas.get(local).posicao();
                persianas.get(local).posicionar(valor);
            }
            default -> throw new IllegalArgumentException("Ação desconhecida: " + acao);
        }
        historico.push(new AcaoExecutada(acao, local, anterior));
    }

    public void desfazer() {
        if (historico.isEmpty()) {
            throw new IllegalStateException("Nada para desfazer");
        }
        AcaoExecutada ultima = historico.pop();
        // DOR: switch 2 de 2, o "espelho" do primeiro. Esquecer um case aqui é um bug silencioso.
        switch (ultima.acao()) {
            case "LUZ_LIGAR" -> lampadas.get(ultima.local()).desligar();
            case "LUZ_DESLIGAR" -> lampadas.get(ultima.local()).ligar();
            case "LUZ_BRILHO" -> lampadas.get(ultima.local()).ajustarBrilho(ultima.valorAnterior());
            case "AR_LIGAR" -> ares.get(ultima.local()).desligar();
            case "AR_DESLIGAR" -> ares.get(ultima.local()).ligar();
            case "AR_TEMPERATURA" -> ares.get(ultima.local()).ajustarTemperatura(ultima.valorAnterior());
            case "PERSIANA_POSICAO" -> persianas.get(ultima.local()).posicionar(ultima.valorAnterior());
            default -> throw new IllegalStateException("Não sei desfazer: " + ultima.acao());
        }
    }

    public int tamanhoDoHistorico() {
        return historico.size();
    }
}
