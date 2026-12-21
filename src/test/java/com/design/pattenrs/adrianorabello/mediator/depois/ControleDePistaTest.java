package com.design.pattenrs.adrianorabello.mediator.depois;

import com.design.pattenrs.adrianorabello.mediator.depois.domain.Aeronave;
import com.design.pattenrs.adrianorabello.mediator.depois.domain.EstadoDaAeronave;
import com.design.pattenrs.adrianorabello.mediator.depois.torre.TorreDeControle;
import com.design.pattenrs.adrianorabello.mediator.depois.torre.TorreDePistaUnica;
import com.design.pattenrs.adrianorabello.mediator.depois.torre.TorreDeVariasPistas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.design.pattenrs.adrianorabello.mediator.depois.domain.EstadoDaAeronave.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Mediator (depois): controle de pista")
class ControleDePistaTest {

    private final TorreDePistaUnica torre = new TorreDePistaUnica();

    private Aeronave aeronave(String prefixo, EstadoDaAeronave estado) {
        return new Aeronave(prefixo, estado, torre);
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

            assertThat(torre.comunicacoes()).containsExactly(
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

    @Nested
    @DisplayName("Nova demanda: segunda pista")
    class NovaDemanda {

        @Test
        @DisplayName("com duas pistas, dois pousos simultâneos; a terceira aguarda")
        void duasPistas() {
            TorreDeVariasPistas torreNova = new TorreDeVariasPistas(2);
            Aeronave a = new Aeronave("PT-AAA", EM_VOO, torreNova);
            Aeronave b = new Aeronave("PT-BBB", EM_VOO, torreNova);
            Aeronave c = new Aeronave("PT-CCC", EM_SOLO, torreNova);

            a.solicitarPouso();
            b.solicitarPouso();
            c.solicitarDecolagem();
            assertThat(List.of(a.estado(), b.estado(), c.estado())).containsExactly(POUSANDO, POUSANDO, AGUARDANDO_DECOLAGEM);

            a.liberarPista();
            assertThat(c.estado()).isEqualTo(DECOLANDO);
        }
    }

    @Nested
    @DisplayName("Benefícios do Mediator")
    class Beneficios {

        @Test
        @DisplayName("a aeronave só conversa com a torre (uma torre fake prova isso)")
        void soConversaComATorre() {
            List<String> pedidos = new ArrayList<>();
            TorreDeControle torreFake = new TorreDeControle() {
                public void solicitarPouso(Aeronave a) { pedidos.add("pouso " + a.prefixo()); a.autorizarPouso(); }
                public void solicitarDecolagem(Aeronave a) { pedidos.add("decolagem " + a.prefixo()); }
                public void pistaLiberada(Aeronave a) { pedidos.add("liberou " + a.prefixo()); }
            };
            Aeronave a = new Aeronave("PT-AAA", EM_VOO, torreFake);

            a.solicitarPouso();
            a.liberarPista();

            assertThat(pedidos).containsExactly("pouso PT-AAA", "liberou PT-AAA");
            assertThat(a.estado()).isEqualTo(EM_SOLO);
        }
    }
}
