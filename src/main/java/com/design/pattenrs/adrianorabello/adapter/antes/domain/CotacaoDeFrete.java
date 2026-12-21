package com.design.pattenrs.adrianorabello.adapter.antes.domain;

import java.math.BigDecimal;

public record CotacaoDeFrete(String transportadora, BigDecimal valor, int prazoEmDias) {
}
