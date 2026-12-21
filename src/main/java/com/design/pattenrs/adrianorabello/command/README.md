# Command

> **Intenção (GoF):** encapsular uma **requisição como um objeto**, permitindo parametrizar clientes
> com diferentes requisições, **enfileirar** ou **registrar** requisições e suportar operações que
> podem ser **desfeitas**.

Quando a ação vira um objeto, ela pode ser guardada numa lista (histórico/desfazer), enviada para uma
fila, agendada, registrada em log ou combinada com outras (macro).

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF            | Classe                                                                 |
|----------------------|------------------------------------------------------------------------|
| **Command**          | `comando/Comando` (`executar()`, `desfazer()`)                         |
| **ConcreteCommand**  | `LigarLampada`, `AjustarBrilho`, `LigarArCondicionado`, `AjustarTemperatura`, `PosicionarPersiana` |
| **MacroCommand**     | `comando/ComandoComposto` + `comando/ModoCinema` (nova demanda)        |
| **Receiver**         | `dispositivo/Lampada`, `dispositivo/ArCondicionado`, `dispositivo/Persiana` |
| **Invoker**          | `application/CentralDeAutomacao`, que executa e guarda o histórico      |
| **Client**           | Quem cria os comandos e entrega à central (o app, ou aqui os testes)   |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Comando {
        <<interface>>
        +executar()
        +desfazer()
    }
    class CentralDeAutomacao {
        -Deque~Comando~ historico
        +executar(Comando)
        +desfazer()
    }
    class AjustarBrilho {
        -Lampada lampada
        -int novoBrilho
        -int brilhoAnterior
    }
    class ComandoComposto {
        -List~Comando~ comandos
    }
    CentralDeAutomacao o--> Comando : histórico
    Comando <|.. LigarLampada
    Comando <|.. AjustarBrilho
    Comando <|.. LigarArCondicionado
    Comando <|.. AjustarTemperatura
    Comando <|.. PosicionarPersiana
    Comando <|.. ComandoComposto
    ComandoComposto o--> Comando
    AjustarBrilho --> Lampada : receiver
```

## Antes x Depois

| Critério             | Antes                                         | Depois                                     |
|----------------------|-----------------------------------------------|--------------------------------------------|
| Representação da ação| `String` + `switch`                           | Objeto com `executar`/`desfazer`           |
| Desfazer             | 2º `switch` espelhado e frágil                | Cada comando sabe se reverter              |
| Erro de digitação    | Só em runtime                                 | Não compila                                |
| Macro (Modo Cinema)  | Lógica especial na central                    | `ComandoComposto`, sem tocar na central    |
| Central              | Conhece todos os dispositivos e operações     | Só conhece a interface `Comando`           |

## Quando NÃO usar

- Ações simples, sem desfazer, fila ou log: uma chamada direta de método (ou uma lambda) basta.
- Muitas classes pequenas: para comandos sem `desfazer`, `Runnable` ou lambdas cumprem o papel.
- Desfazer exige que o comando guarde estado suficiente. Para estados grandes, combine com **Memento**.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.command.**'
```
