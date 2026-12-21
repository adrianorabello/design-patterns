# Requirement: central de automação residencial com "desfazer"

## Contexto

A startup **CasaViva** vende uma central de automação residencial. Pelo app, o morador liga luzes,
ajusta o brilho, controla o ar-condicionado e as persianas. O recurso mais pedido no suporte é o
**"desfazer"**: voltar a casa ao estado anterior depois de um toque errado.

## Requisitos

Dispositivos (estado inicial entre parênteses):

- **Lâmpada** (desligada, brilho 100): ligar, desligar e ajustar brilho (0 a 100).
- **Ar-condicionado** (desligado, 24 °C): ligar, desligar e ajustar temperatura (16 a 30).
- **Persiana** (posição 100, ou seja, aberta): posicionar de 0 a 100.

Central:

- Executa ações sobre os dispositivos e guarda o **histórico**.
- `desfazer()` reverte a **última** ação, restaurando exatamente o estado anterior. Chamadas seguidas
  revertem em ordem inversa.
- `desfazer()` sem histórico → `IllegalStateException`.
- Valor fora da faixa → `IllegalArgumentException`, e a ação **não** entra no histórico.

## Critérios de aceite

- Ajustar o brilho da sala de 100 para 30 e desfazer → brilho volta a **100**.
- Ligar o ar do quarto, ajustar para 22 °C e desfazer duas vezes → **24 °C e desligado**.
- Ajustar o brilho para 150 → erro, e o histórico continua vazio.

## O problema no código `antes`

`antes/application/CentralDeAutomacao` recebe ações como **texto** (`"LUZ_BRILHO"`, `"AR_LIGAR"`…):

- `executar` tem um `switch` gigante, e `desfazer` tem **outro `switch` espelhado**, que precisa ser mantido em
  sincronia à mão. Esquecer um `case` em `desfazer` é um bug silencioso;
- um erro de digitação (`"LUZ_LIGRA"`) só aparece em tempo de execução;
- a central conhece todos os dispositivos e todas as operações (classe deus);
- não há como agrupar ações, enfileirar, agendar ou reaproveitar uma ação.

## Nova demanda

> "Queremos o botão **Modo Cinema**: brilho da sala em 10, persiana fechada (0) e ar ligado em 22 °C.
> E um único 'desfazer' tem que reverter **tudo**."

No `antes`, isso exige um `case` novo em `executar` e uma lógica de desfazer com vários estados
anteriores. No `depois`, é um **comando composto** (`ComandoComposto`) montado por `ModoCinema`, sem
mudar a central.

## Solução esperada

Aplicar **Command**: cada ação vira um objeto com `executar()` e `desfazer()`, que guarda o que
precisa para se reverter. A central só empilha e desempilha comandos. Detalhes em [README.md](README.md).
