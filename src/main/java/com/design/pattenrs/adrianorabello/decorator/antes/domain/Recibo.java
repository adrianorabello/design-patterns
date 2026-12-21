package com.design.pattenrs.adrianorabello.decorator.antes.domain;

import java.math.BigDecimal;
import java.util.List;

public record Recibo(BigDecimal valor, List<String> itens) {
}
