package com.design.pattenrs.adrianorabello.command.depois.comando;

/**
 * Papel no padrão: Command.
 * Uma ação da casa transformada em objeto: sabe se executar e se desfazer.
 */
public interface Comando {

    void executar();

    void desfazer();
}
