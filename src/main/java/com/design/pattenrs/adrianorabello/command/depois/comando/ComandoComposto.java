package com.design.pattenrs.adrianorabello.command.depois.comando;

import java.util.List;

/**
 * Papel no padrão: MacroCommand (Command + Composite).
 * Executa vários comandos em ordem e desfaz em ordem INVERSA. Para a central, é um comando como outro qualquer.
 */
public class ComandoComposto implements Comando {

    private final List<Comando> comandos;

    public ComandoComposto(List<Comando> comandos) {
        this.comandos = List.copyOf(comandos);
    }

    @Override
    public void executar() {
        comandos.forEach(Comando::executar);
    }

    @Override
    public void desfazer() {
        comandos.reversed().forEach(Comando::desfazer);
    }
}
