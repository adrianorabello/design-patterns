# State

> **Intenção (GoF):** permitir que um objeto **altere seu comportamento quando seu estado interno muda**.
> O objeto parecerá ter mudado de classe.

Em vez de um `enum` + `if/switch` em todo método, **cada estado é um objeto** que sabe o que pode e o
que não pode fazer, e para qual estado ir depois. O contexto só delega ao estado atual.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF         | Classe                                                                        |
|-------------------|-------------------------------------------------------------------------------|
| **Context**       | `domain/Chamado`, que guarda o estado atual e delega as ações a ele           |
| **State**         | `estado/EstadoDoChamado`, interface com todas as ações (padrão: "não permitido") |
| **ConcreteState** | `Aberto`, `EmAtendimento`, `AguardandoCliente`, `Resolvido`, `Fechado`, `Escalado` (nova demanda) |

Decisão de design: **os próprios estados decidem a transição** (`chamado.mudarPara(new Resolvido())`).
A alternativa é o contexto decidir. Ela centraliza o fluxo, mas devolve parte dos `if` ao contexto.

## Diagrama (`depois`)

```mermaid
classDiagram
    class Chamado {
        -EstadoDoChamado estado
        +atender(agente)
        +solicitarInformacao()
        +responderCliente()
        +resolver(solucao)
        +reabrir()
        +fechar()
        +escalar()
        ~mudarPara(EstadoDoChamado)
    }
    class EstadoDoChamado {
        <<interface>>
        +status() Status
        +sla() String
        +atender(Chamado, agente)
        +resolver(Chamado, solucao)
        ...
    }
    Chamado o--> EstadoDoChamado : estado atual
    EstadoDoChamado <|.. Aberto
    EstadoDoChamado <|.. EmAtendimento
    EstadoDoChamado <|.. AguardandoCliente
    EstadoDoChamado <|.. Resolvido
    EstadoDoChamado <|.. Fechado
    EstadoDoChamado <|.. Escalado
```

## Antes x Depois

| Critério                      | Antes                                     | Depois                                  |
|-------------------------------|-------------------------------------------|-----------------------------------------|
| Onde estão as regras do estado| Espalhadas em `if` por todos os métodos   | Juntas, numa classe por estado          |
| Novo estado (ESCALADO)        | Enum + todos os métodos + `switch`        | Nova classe + transição de entrada      |
| Ação inválida                 | Depende de cada `if` estar certo          | Padrão da interface: "não permitido"    |
| Leitura                       | "O que pode em X?" exige ler tudo         | Abra a classe `X`                       |

## State x Strategy

A estrutura é a mesma (contexto + interface + implementações). A diferença é a intenção:
- na **Strategy** o *cliente escolhe* o algoritmo, e as estratégias não se conhecem;
- no **State** os *próprios estados trocam* o estado do contexto conforme as ações acontecem.

## Quando NÃO usar

- Poucos estados e poucas regras: um `enum` com um `switch` bem escrito é mais simples.
- Se as transições são **dados** (configuráveis pelo usuário), prefira uma tabela de transições ou uma
  *state machine* (ex.: Spring Statemachine) a classes fixas.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.state.**'
```
