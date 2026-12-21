package com.design.pattenrs.adrianorabello.memento.depois.domain;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Papel no padrão: Originator.
 * Dona do estado. É a ÚNICA que sabe criar um Memento e restaurar a partir dele.
 * Não existe nenhum setter público: as regras de negócio nunca podem ser contornadas.
 */
public class ConfiguracaoDoCarro {

    private static final BigDecimal PRECO_BASE = new BigDecimal("90000");

    private Cor cor = Cor.BRANCO;
    private Motor motor = Motor.MOTOR_1_0;
    private final Set<Opcional> opcionais = EnumSet.noneOf(Opcional.class);
    private Rodas rodas = Rodas.ARO_16; // NOVA DEMANDA: campo novo só aqui e no Memento abaixo

    public void escolherCor(Cor cor) {
        this.cor = cor;
    }

    public void escolherMotor(Motor motor) {
        if (motor == Motor.MOTOR_1_0 && opcionais.contains(Opcional.TETO_SOLAR)) {
            throw new IllegalStateException("Teto solar exige motor 1.6 ou superior");
        }
        this.motor = motor;
    }

    public void adicionarOpcional(Opcional opcional) {
        if (opcional == Opcional.TETO_SOLAR && motor == Motor.MOTOR_1_0) {
            throw new IllegalStateException("Teto solar exige motor 1.6 ou superior");
        }
        opcionais.add(opcional);
    }

    public void escolherRodas(Rodas rodas) {
        this.rodas = rodas;
    }

    public BigDecimal preco() {
        BigDecimal preco = PRECO_BASE.add(cor.acrescimo()).add(motor.acrescimo()).add(rodas.acrescimo());
        for (Opcional opcional : opcionais) {
            preco = preco.add(opcional.acrescimo());
        }
        return preco;
    }

    // ---- Operações do Memento ----

    /** Cria um snapshot do estado atual. A cópia profunda é feita aqui, por quem conhece o estado. */
    public Memento salvar() {
        return new Memento(cor, motor, opcionais.isEmpty() ? EnumSet.noneOf(Opcional.class) : EnumSet.copyOf(opcionais), rodas);
    }

    /** Volta ao estado do snapshot. Lê os campos privados do Memento (só a classe externa consegue). */
    public void restaurar(Memento memento) {
        this.cor = memento.cor;
        this.motor = memento.motor;
        this.opcionais.clear();
        this.opcionais.addAll(memento.opcionais);
        this.rodas = memento.rodas;
    }

    // Getters somente leitura (para exibir na tela); nada de setters.
    public Cor cor() { return cor; }
    public Motor motor() { return motor; }
    public Set<Opcional> opcionais() { return Collections.unmodifiableSet(opcionais); }
    public Rodas rodas() { return rodas; }

    /**
     * Papel no padrão: Memento.
     * Campos e construtor PRIVADOS: para quem está fora de ConfiguracaoDoCarro, é uma caixa-preta.
     */
    public static final class Memento {

        private final Cor cor;
        private final Motor motor;
        private final Set<Opcional> opcionais;
        private final Rodas rodas;

        private Memento(Cor cor, Motor motor, Set<Opcional> opcionais, Rodas rodas) {
            this.cor = cor;
            this.motor = motor;
            this.opcionais = opcionais;
            this.rodas = rodas;
        }
    }
}
