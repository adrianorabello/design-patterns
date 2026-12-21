package com.design.pattenrs.adrianorabello.prototype.antes;

import com.design.pattenrs.adrianorabello.prototype.antes.application.CatalogoDePacotes;
import com.design.pattenrs.adrianorabello.prototype.antes.domain.Hospedagem;
import com.design.pattenrs.adrianorabello.prototype.antes.domain.PacoteCruzeiro;
import com.design.pattenrs.adrianorabello.prototype.antes.domain.PacoteDeViagem;
import com.design.pattenrs.adrianorabello.prototype.antes.domain.Passeio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Prototype (antes): catálogo de pacotes")
class CatalogoDePacotesTest {

    private CatalogoDePacotes catalogo;

    @BeforeEach
    void prepararCatalogo() {
        catalogo = new CatalogoDePacotes();
        PacoteDeViagem nordeste = new PacoteDeViagem("Nordeste Clássico", "Natal", 5,
                new BigDecimal("400"), new Hospedagem("Pousada Sol", 4));
        nordeste.adicionarPasseio(new Passeio("Buggy", new BigDecimal("150")));
        nordeste.adicionarPasseio(new Passeio("Mergulho", new BigDecimal("250")));
        catalogo.registrar(nordeste);

        PacoteCruzeiro caribe = new PacoteCruzeiro("Cruzeiro Caribe", "Caribe", 7,
                new BigDecimal("600"), new Hospedagem("Navio Aurora", 5), "Varanda");
        caribe.adicionarPasseio(new Passeio("Snorkel", new BigDecimal("200")));
        catalogo.registrar(caribe);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("proposta copia o modelo e recebe o cliente")
        void copiaModelo() {
            PacoteDeViagem proposta = catalogo.criarProposta("Nordeste Clássico", "Ana");

            assertThat(proposta.getCliente()).isEqualTo("Ana");
            assertThat(proposta.precoTotal()).isEqualByComparingTo("2400");
            assertThat(proposta).isNotSameAs(catalogo.modelo("Nordeste Clássico"));
        }

        @Test
        @DisplayName("personalizar a proposta não altera o modelo")
        void personalizacaoIndependente() {
            PacoteDeViagem proposta = catalogo.criarProposta("Nordeste Clássico", "Ana");
            proposta.adicionarPasseio(new Passeio("Jangada", new BigDecimal("90")));

            assertThat(proposta.precoTotal()).isEqualByComparingTo("2490");
            assertThat(catalogo.modelo("Nordeste Clássico").precoTotal()).isEqualByComparingTo("2400");
        }

        @Test
        @DisplayName("proposta de cruzeiro continua sendo cruzeiro, com cabine e taxa portuária")
        void cruzeiro() {
            PacoteDeViagem proposta = catalogo.criarProposta("Cruzeiro Caribe", "Bia");

            assertThat(proposta).isInstanceOf(PacoteCruzeiro.class);
            assertThat(((PacoteCruzeiro) proposta).getCabine()).isEqualTo("Varanda");
            assertThat(proposta.precoTotal()).isEqualByComparingTo("4700");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("modelo inexistente é rejeitado")
        void modeloInexistente() {
            assertThatThrownBy(() -> catalogo.criarProposta("Lua de Mel em Marte", "Ana"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
