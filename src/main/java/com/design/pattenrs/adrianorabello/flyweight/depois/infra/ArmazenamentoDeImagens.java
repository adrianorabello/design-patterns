package com.design.pattenrs.adrianorabello.flyweight.depois.infra;

/**
 * Simula a leitura da imagem da visão do setor (disco/S3): ~4 KB por imagem.
 * Conta quantas leituras foram feitas, para tornar o custo visível.
 */
public class ArmazenamentoDeImagens {

    public static final int TAMANHO_DA_IMAGEM = 4 * 1024;

    private int leituras;

    public byte[] carregarVisao(String nomeDoSetor) {
        leituras++;
        byte[] imagem = new byte[TAMANHO_DA_IMAGEM];
        imagem[0] = (byte) nomeDoSetor.hashCode();
        return imagem;
    }

    public int leituras() {
        return leituras;
    }
}
