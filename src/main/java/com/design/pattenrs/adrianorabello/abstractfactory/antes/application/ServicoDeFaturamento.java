package com.design.pattenrs.adrianorabello.abstractfactory.antes.application;

import com.design.pattenrs.adrianorabello.abstractfactory.antes.domain.DocumentoFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.antes.domain.Pais;
import com.design.pattenrs.adrianorabello.abstractfactory.antes.domain.Venda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Versão "sem padrão": o serviço decide TUDO sobre cada país.
 * Repare nos três switch independentes: nada impede que um país novo
 * seja tratado em um switch e esquecido em outro.
 */
public class ServicoDeFaturamento {

    public DocumentoFiscal faturar(Venda venda, Pais pais) {
        if (pais == null) {
            throw new IllegalArgumentException("País é obrigatório");
        }

        // DOR 1: regra de imposto espalhada aqui...
        BigDecimal aliquota;
        String nomeDoImposto;
        switch (pais) {
            case BRASIL -> {
                aliquota = new BigDecimal("0.18");
                nomeDoImposto = "ICMS";
            }
            case PORTUGAL -> {
                aliquota = new BigDecimal("0.23");
                nomeDoImposto = "IVA";
            }
            default -> throw new IllegalArgumentException("País não suportado: " + pais);
        }
        BigDecimal imposto = venda.valor().multiply(aliquota).setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal total = venda.valor().add(imposto);

        // DOR 2: ...o tipo de documento em outro switch...
        String tipo = switch (pais) {
            case BRASIL -> "NF-e";
            case PORTUGAL -> "Fatura";
        };

        // DOR 3: ...e a formatação de moeda em um terceiro. Três lugares para lembrar a cada país novo.
        String valorFormatado = formatar(venda.valor(), pais);
        String impostoFormatado = formatar(imposto, pais);
        String totalFormatado = formatar(total, pais);

        String percentual = aliquota.movePointRight(2).stripTrailingZeros().toPlainString();
        String texto = tipo + " | Cliente: " + venda.cliente()
                + " | Valor: " + valorFormatado
                + " | " + nomeDoImposto + " (" + percentual + "%): " + impostoFormatado
                + " | Total: " + totalFormatado;

        return new DocumentoFiscal(tipo, venda.cliente(), venda.valor(), imposto, total, texto);
    }

    private String formatar(BigDecimal valor, Pais pais) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        String numero = new DecimalFormat("#,##0.00", simbolos).format(valor);
        return switch (pais) {
            case BRASIL -> "R$ " + numero;
            case PORTUGAL -> numero + " €";
        };
    }
}
