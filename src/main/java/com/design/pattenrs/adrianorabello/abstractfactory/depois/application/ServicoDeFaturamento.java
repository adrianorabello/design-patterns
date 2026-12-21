package com.design.pattenrs.adrianorabello.abstractfactory.depois.application;

import com.design.pattenrs.adrianorabello.abstractfactory.depois.domain.DocumentoFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.domain.Venda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.CalculadoraDeImposto;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FabricaFiscal;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.FormatadorDeMoeda;
import com.design.pattenrs.adrianorabello.abstractfactory.depois.fabrica.ModeloDeDocumento;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Papel no padrão: Client.
 * Não existe nenhum "if país" aqui: o serviço só conhece as interfaces abstratas.
 */
public class ServicoDeFaturamento {

    // O cliente recebe a fábrica pronta (injeção pelo construtor) e não sabe qual país ela representa.
    private final FabricaFiscal fabrica;

    public ServicoDeFaturamento(FabricaFiscal fabrica) {
        this.fabrica = Objects.requireNonNull(fabrica, "Fábrica fiscal é obrigatória");
    }

    public DocumentoFiscal faturar(Venda venda) {
        // Os três produtos vêm da MESMA fábrica, então é impossível misturar países.
        CalculadoraDeImposto calculadora = fabrica.criarCalculadoraDeImposto();
        FormatadorDeMoeda formatador = fabrica.criarFormatadorDeMoeda();
        ModeloDeDocumento modelo = fabrica.criarModeloDeDocumento();

        BigDecimal imposto = calculadora.calcular(venda.valor());
        BigDecimal total = venda.valor().add(imposto);

        String percentual = calculadora.aliquota().movePointRight(2).stripTrailingZeros().toPlainString();
        String texto = modelo.montar(
                venda.cliente(),
                formatador.formatar(venda.valor()),
                calculadora.nome() + " (" + percentual + "%)",
                formatador.formatar(imposto),
                formatador.formatar(total));

        return new DocumentoFiscal(modelo.tipo(), venda.cliente(), venda.valor(), imposto, total, texto);
    }
}
