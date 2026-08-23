package com.design.pattenrs.adrianorabello.factory;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class NotificadorFactory {

    private final Map<TipoNotificacao, Notificador> notificadores;

    public NotificadorFactory(List<Notificador> notificadores) {
        this.notificadores = notificadores.stream()
                .collect(Collectors.toMap(Notificador::tipo, Function.identity()));
    }

    public Notificador criarNotificador(TipoNotificacao tipoNotificacao) {
        Objects.requireNonNull(tipoNotificacao, "Tipo de notificação não pode ser nulo");
        Notificador notificador = notificadores.get(tipoNotificacao);
        if (notificador == null) {
            throw new IllegalArgumentException("Nenhum notificador para o tipo " + tipoNotificacao);
        }
        return notificador;
    }
}
