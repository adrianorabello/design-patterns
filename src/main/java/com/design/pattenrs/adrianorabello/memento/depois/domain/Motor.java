package com.design.pattenrs.adrianorabello.memento.depois.domain;

import java.math.BigDecimal;

public enum Motor {
    MOTOR_1_0("0"),
    MOTOR_1_6("8000"),
    MOTOR_2_0_TURBO("18000");

    private final BigDecimal acrescimo;

    Motor(String acrescimo) {
        this.acrescimo = new BigDecimal(acrescimo);
    }

    public BigDecimal acrescimo() {
        return acrescimo;
    }
}
