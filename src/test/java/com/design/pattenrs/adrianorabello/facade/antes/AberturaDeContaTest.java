package com.design.pattenrs.adrianorabello.facade.antes;

import com.design.pattenrs.adrianorabello.facade.antes.canal.AppMobile;
import com.design.pattenrs.adrianorabello.facade.antes.canal.InternetBanking;
import com.design.pattenrs.adrianorabello.facade.antes.domain.AberturaRecusadaException;
import com.design.pattenrs.adrianorabello.facade.antes.domain.ContaAberta;
import com.design.pattenrs.adrianorabello.facade.antes.domain.SolicitacaoDeConta;
import com.design.pattenrs.adrianorabello.facade.antes.infra.BureauDeCredito;
import com.design.pattenrs.adrianorabello.facade.antes.infra.CoreBancario;
import com.design.pattenrs.adrianorabello.facade.antes.infra.EmissorDeCartao;
import com.design.pattenrs.adrianorabello.facade.antes.infra.NotificadorDeEmail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Facade (antes): abertura de conta digital")
class AberturaDeContaTest {

    private static final String CPF = "12345678901";

    private final BureauDeCredito bureau = new BureauDeCredito();
    private final CoreBancario core = new CoreBancario();
    private final NotificadorDeEmail notificador = new NotificadorDeEmail();
    private final AppMobile app = new AppMobile(bureau, core, new EmissorDeCartao(), notificador);
    private final InternetBanking internetBanking = new InternetBanking(bureau, core, new EmissorDeCartao(), notificador);

    private final SolicitacaoDeConta ana = new SolicitacaoDeConta("Ana", CPF, "ana@email.com");

    @Nested
    @DisplayName("Caminho feliz")
    class CaminhoFeliz {

        @Test
        @DisplayName("score 850 pelo app: limite de R$ 5.000 e e-mail de boas-vindas")
        void scoreAlto() {
            bureau.registrarScore(CPF, 850);

            ContaAberta conta = app.abrirConta(ana);

            assertThat(conta.numeroDaConta()).isEqualTo("0001-1");
            assertThat(conta.finalDoCartao()).isEqualTo("0001");
            assertThat(conta.limiteDoCartao()).isEqualByComparingTo("5000.00");
            assertThat(notificador.enviados()).containsExactly("ana@email.com: Olá Ana, sua conta 0001-1 está pronta!");
        }

        @Test
        @DisplayName("score 650 pelo internet banking: limite de R$ 2.000")
        void scoreMedio() {
            bureau.registrarScore(CPF, 650);

            assertThat(internetBanking.abrirConta(ana).limiteDoCartao()).isEqualByComparingTo("2000.00");
        }

        @Test
        @DisplayName("score 450: limite de R$ 500")
        void scoreBaixo() {
            bureau.registrarScore(CPF, 450);

            assertThat(app.abrirConta(ana).limiteDoCartao()).isEqualByComparingTo("500.00");
        }

        @Test
        @DisplayName("app e internet banking produzem o mesmo resultado")
        void canaisIguais() {
            bureau.registrarScore(CPF, 850);

            ContaAberta pelaApp = app.abrirConta(ana);
            ContaAberta pelaWeb = internetBanking.abrirConta(ana);

            assertThat(pelaWeb.limiteDoCartao()).isEqualByComparingTo(pelaApp.limiteDoCartao());
            assertThat(pelaWeb.finalDoCartao()).isEqualTo(pelaApp.finalDoCartao());
        }
    }

    @Nested
    @DisplayName("Caminhos de erro")
    class CaminhosDeErro {

        @Test
        @DisplayName("score 350: recusa sem criar conta nem enviar e-mail")
        void recusada() {
            bureau.registrarScore(CPF, 350);

            assertThatThrownBy(() -> app.abrirConta(ana)).isInstanceOf(AberturaRecusadaException.class);
            assertThat(core.quantidadeDeContas()).isZero();
            assertThat(notificador.enviados()).isEmpty();
        }

        @Test
        @DisplayName("CPF com menos de 11 dígitos é rejeitado")
        void cpfInvalido() {
            assertThatThrownBy(() -> new SolicitacaoDeConta("Ana", "123", "ana@email.com"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
