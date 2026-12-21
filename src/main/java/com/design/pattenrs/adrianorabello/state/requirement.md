# Requirement: ciclo de vida do chamado de suporte

## Contexto

O **HelpTI** é o sistema de chamados do suporte interno de uma rede de hospitais. Cada chamado passa por
vários **estados**, e as ações permitidas (atender, pedir informação, resolver, fechar, reabrir) **e
o SLA** dependem do estado em que ele está. Ações fora de hora (resolver um chamado que ninguém atendeu)
causam retrabalho e multa contratual.

## Requisitos

```mermaid
stateDiagram-v2
    [*] --> ABERTO
    ABERTO --> EM_ATENDIMENTO : atender(agente)
    EM_ATENDIMENTO --> AGUARDANDO_CLIENTE : solicitarInformacao()
    AGUARDANDO_CLIENTE --> EM_ATENDIMENTO : responderCliente()
    EM_ATENDIMENTO --> RESOLVIDO : resolver(solucao)
    RESOLVIDO --> EM_ATENDIMENTO : reabrir()
    RESOLVIDO --> FECHADO : fechar()
    FECHADO --> [*]
```

| Estado               | SLA exibido                           |
|----------------------|---------------------------------------|
| `ABERTO`             | `4h para primeiro atendimento`        |
| `EM_ATENDIMENTO`     | `24h para solução`                    |
| `AGUARDANDO_CLIENTE` | `pausado`                             |
| `RESOLVIDO`          | `fecha automaticamente em 72h`        |
| `FECHADO`            | `encerrado`                           |

- Qualquer ação fora do diagrama → `IllegalStateException("Não é possível <ação> um chamado <ESTADO>")`.
- `atender` exige agente (não vazio) e `resolver` exige solução (não vazia) → `IllegalArgumentException`.
- Reabrir mantém o agente responsável e limpa a solução.
- O chamado guarda o histórico dos estados pelos quais passou.

## Critérios de aceite

- Ciclo completo: ABERTO → EM_ATENDIMENTO → AGUARDANDO_CLIENTE → EM_ATENDIMENTO → RESOLVIDO → FECHADO.
- Resolver um chamado ABERTO → `IllegalStateException`. Reabrir um chamado FECHADO → `IllegalStateException`.

## O problema no código `antes`

`antes/domain/Chamado` guarda o estado num `enum` e **cada método começa com `if (status != ...)`**, e
`sla()` é um `switch`:

- as regras de um mesmo estado ficam **espalhadas** por todos os métodos;
- um estado novo obriga a revisar **todos** os métodos e `switch` (é fácil esquecer um);
- a classe cresce a cada regra, e entender "o que pode acontecer em AGUARDANDO_CLIENTE" exige ler a classe inteira.

## Nova demanda

> "Chamados complexos precisam ser **escalados para o nível 2**: novo estado `ESCALADO`, que vem de
> `EM_ATENDIMENTO` via `escalar()`, pode ser resolvido normalmente e tem SLA `8h com especialista`. Em
> `ESCALADO` não é permitido pedir informação ao cliente."

No `antes`, isso significa mexer no enum, em quase todos os métodos e no `switch`. No `depois`, é a
classe nova `Escalado` e a transição `escalar()` em `EmAtendimento`.

## Solução esperada

Aplicar **State**: cada estado vira uma classe que implementa as ações permitidas nele e decide a
transição seguinte. O `Chamado` delega ao estado atual. Detalhes em [README.md](README.md).
