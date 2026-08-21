package com.design.pattenrs.adrianorabello.factory.antes;

/**
 * Versão "antes" da refatoração — este código está errado de propósito.
 *
 * <p>É o ponto de partida do vídeo. Os problemas que ele carrega:
 *
 * <ol>
 *   <li><b>SRP</b> — decide qual notificador usar e envia a mensagem, no mesmo método.</li>
 *   <li><b>Acoplamento</b> — quatro nomes concretos aparecem aqui dentro.</li>
 *   <li><b>Sem abstração</b> — as implementações não têm tipo nem método em comum,
 *       por isso o {@code switch} é obrigatório.</li>
 *   <li><b>OCP</b> — cada canal novo obriga a abrir esta classe.</li>
 *   <li><b>Falha silenciosa</b> — sem {@code default}, um tipo não tratado perde a
 *       mensagem sem erro nenhum.</li>
 * </ol>
 *
 * <p>A versão refatorada está em {@code com.design.pattenrs.adrianorabello.factory}.
 */
public class NotificadorService {

    public NotificadorService() {
    }

    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {

        switch (tipoNotificacao) {
            case EMAIL:
                NotificadorEmail notificadorEmail = new NotificadorEmail();
                notificadorEmail.enviarNotificacaoEmail(mensagem);
                break;
            case SMS:
                NotificadorSMS notificadorSMS = new NotificadorSMS();
                notificadorSMS.enviarNotificacaoSMS(mensagem);
                break;
        }
    }
}
