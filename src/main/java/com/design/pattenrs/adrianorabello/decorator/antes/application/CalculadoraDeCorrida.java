package com.design.pattenrs.adrianorabello.decorator.antes.application;

import com.design.pattenrs.adrianorabello.decorator.antes.domain.Corrida;
import com.design.pattenrs.adrianorabello.decorator.antes.domain.Recibo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Versão "sem padrão": um método que conhece todos os adicionais.
 */
public class CalculadoraDeCorrida {

    private static final BigDecimal BANDEIRADA = new BigDecimal("5.00");
    private static final BigDecimal POR_KM = new BigDecimal("1.80");
    private static final BigDecimal POR_MINUTO = new BigDecimal("0.35");
    private static final BigDecimal TAXA_PET = new BigDecimal("8.00");

    // DOR: um parâmetro por adicional. O próximo adicional muda esta assinatura e todas as chamadas.
    public Recibo calcular(Corrida corrida, boolean pet, BigDecimal pedagio, BigDecimal fatorDinamico) {
        List<String> itens = new ArrayList<>();

        BigDecimal valor = BANDEIRADA
                .add(POR_KM.multiply(corrida.distanciaKm()))
                .add(POR_MINUTO.multiply(BigDecimal.valueOf(corrida.duracaoMinutos())));
        itens.add("Corrida base: " + valor.setScale(2, RoundingMode.HALF_EVEN).toPlainString());

        // DOR: cada adicional é um if colado no anterior, e a ordem fica escondida no código.
        if (pedagio != null) {
            if (pedagio.signum() < 0) {
                throw new IllegalArgumentException("Pedágio não pode ser negativo");
            }
            valor = valor.add(pedagio);
            itens.add("Pedágio: " + pedagio.setScale(2, RoundingMode.HALF_EVEN).toPlainString());
        }
        if (pet) {
            valor = valor.add(TAXA_PET);
            itens.add("Pet: " + TAXA_PET.toPlainString());
        }
        if (fatorDinamico != null) {
            if (fatorDinamico.compareTo(BigDecimal.ONE) < 0 || fatorDinamico.compareTo(new BigDecimal("3.0")) > 0) {
                throw new IllegalArgumentException("Fator dinâmico deve estar entre 1.0 e 3.0");
            }
            valor = valor.multiply(fatorDinamico);
            itens.add("Dinâmica x" + fatorDinamico.stripTrailingZeros().toPlainString());
        }

        return new Recibo(valor.setScale(2, RoundingMode.HALF_EVEN), itens);
    }
}
