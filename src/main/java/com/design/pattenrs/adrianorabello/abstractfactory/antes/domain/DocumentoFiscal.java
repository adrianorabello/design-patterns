package com.design.pattenrs.adrianorabello.abstractfactory.antes.domain;

import java.math.BigDecimal;

public record DocumentoFiscal(String tipo, String cliente, BigDecimal valor, BigDecimal imposto,
                              BigDecimal total, String texto) {
}
