package com.design.pattenrs.adrianorabello.memento.antes.domain;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

/**
 * Versão "sem padrão": para que o histórico consiga copiar e restaurar,
 * TODO o estado ganhou getters e setters públicos.
 */
public class ConfiguracaoDoCarro {

    private static final BigDecimal PRECO_BASE = new BigDecimal("90000");

    private Cor cor = Cor.BRANCO;
    private Motor motor = Motor.MOTOR_1_0;
    private Set<Opcional> opcionais = EnumSet.noneOf(Opcional.class);

    // ---- Métodos de negócio (com regra) ----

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

    public BigDecimal preco() {
        BigDecimal preco = PRECO_BASE.add(cor.acrescimo()).add(motor.acrescimo());
        for (Opcional opcional : opcionais) {
            preco = preco.add(opcional.acrescimo());
        }
        return preco;
    }

    // ---- DOR: setters públicos SÓ para o histórico restaurar. ----
    // Qualquer código pode chamar setMotor(MOTOR_1_0) com teto solar e furar a regra acima.
    public Cor getCor() { return cor; }
    public void setCor(Cor cor) { this.cor = cor; }
    public Motor getMotor() { return motor; }
    public void setMotor(Motor motor) { this.motor = motor; }
    public Set<Opcional> getOpcionais() { return opcionais; }
    public void setOpcionais(Set<Opcional> opcionais) { this.opcionais = opcionais; }
}
