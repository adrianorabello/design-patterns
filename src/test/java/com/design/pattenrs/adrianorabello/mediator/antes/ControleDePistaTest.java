package com.design.pattenrs.adrianorabello.mediator.antes;

import com.design.pattenrs.adrianorabello.mediator.antes.domain.Aeronave;
import com.design.pattenrs.adrianorabello.mediator.antes.domain.EstadoDaAeronave;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.design.pattenrs.adrianorabello.mediator.antes.domain.EstadoDaAeronave.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Mediator (antes): controle de pista")
class ControleDePistaTest {

    private final List<Aeronave> trafego = new ArrayList<>();
    private final List<String> comunicacoes = new ArrayList<>();

    private Aeronave aeronave(String prefixo, EstadoDaAeronave estado) {
        return new Aeronave(prefixo, estado, trafego, comunicacoes);
    }

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("fila respeita prioridade de pouso e ordem de chegada")
        void prioridadeEOrdem() {
            Aeronave a = aeronave("PT-AAA", EM_VOO);
            Aeronave b = aeronave("PT-BBB", EM_VOO);
            Aeronave c = aeronave("PT-CCC", EM_SOLO);
            Aeronave d = aeronave("PT-DDD", EM_VOO);

            a.solicitarPouso();
            b.solicitarPouso();
            c.solicitarDecolagem();
            d.solicitarPouso();
            assertThat(List.of(a.estado(), b.estado(), c.estado(), d.estado()))
                    .containsExactly(POUSANDO, AGUARDANDO_POUSO, AGUARDANDO_DECOLAGEM, AGUARDANDO_POUSO);

            a.liberarPista();
            assertThat(a.estado()).isEqualTo(EM_SOLO);
            assertThat(b.estado()).isEqualTo(POUSANDO);

            b.liberarPista();
            assertThat(d.estado()).isEqualTo(POUSANDO);
            assertThat(c.estado()).isEqualTo(AGUARDANDO_DECOLAGEM);

            d.liberarPista();
            assertThat(c.estado()).isEqualTo(DECOLANDO);

            c.liberarPista();
            assertThat(c.estado()).isEqualTo(PARTIU);
        }

        @Test
        @DisplayName("todas as comunicações ficam registradas")
        void comunicacoes() {
            Aeronave a = aeronave("PT-AAA", EM_VOO);
            Aeronave c = aeronave("PT-CCC", EM_SOLO);

            a.solicitarPouso();
            c.solicitarDecolagem();
            a.liberarPista();

            assertThat(comunicacoes).containsExactly(
                    "PT-AAA autorizada a pousar", "PT-CCC aguardando para decolar", "PT-CCC autorizada a decolar");
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("não libera pista quem não está nela")
        void liberarSemEstarNaPista() {
            Aeronave a = aeronave("PT-AAA", EM_VOO);

            assertThatThrownBy(a::liberarPista).isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("aeronave em voo não pode pedir decolagem")
        void decolarEmVoo() {
            Aeronave a = aeronave("PT-AAA", EM_VOO);

            assertThatThrownBy(a::solicitarDecolagem).isInstanceOf(IllegalStateException.class);
        }
    }

}
