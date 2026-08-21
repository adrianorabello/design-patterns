package com.design.pattenrs.adrianorabello.factory.antes;

/**
 * Roteiro executável do "antes". Rode com:
 *
 * <pre>
 * ./mvnw compile exec:java -Dexec.mainClass=com.design.pattenrs.adrianorabello.factory.antes.DemoAntes
 * </pre>
 *
 * <p>Ou simplesmente pelo botão de run da IDE.
 */
public class DemoAntes {

    public static void main(String[] args) {

        NotificadorService service = new NotificadorService();

        service.notificar(TipoNotificacao.EMAIL, "Seu pedido foi aprovado");
        service.notificar(TipoNotificacao.SMS, "Seu pedido foi aprovado");

        // PROBLEMA 5 — falha silenciosa.
        //
        // Ao vivo: descomente PUSH no enum TipoNotificacao e a linha abaixo.
        // O código compila, roda, não imprime nada e não lança exceção.
        // A mensagem do cliente simplesmente sumiu.
        //
        // service.notificar(TipoNotificacao.PUSH, "Seu pedido foi aprovado");
    }
}
