package com.design.pattenrs.adrianorabello.command.depois.comando;

import com.design.pattenrs.adrianorabello.command.depois.dispositivo.ArCondicionado;
import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Lampada;
import com.design.pattenrs.adrianorabello.command.depois.dispositivo.Persiana;

import java.util.List;

/**
 * NOVA DEMANDA: "Modo Cinema" é só uma combinação de comandos que já existiam.
 * A central não foi alterada.
 */
public final class ModoCinema {

    private ModoCinema() {
    }

    public static Comando para(Lampada luzDaSala, Persiana persianaDaSala, ArCondicionado arDaSala) {
        return new ComandoComposto(List.of(
                new AjustarBrilho(luzDaSala, 10),
                new PosicionarPersiana(persianaDaSala, 0),
                new LigarArCondicionado(arDaSala),
                new AjustarTemperatura(arDaSala, 22)));
    }
}
