# Decorator

> **Intenção (GoF):** anexar **responsabilidades adicionais** a um objeto **dinamicamente**. Decoradores
> são uma alternativa flexível à herança para estender funcionalidade.

A ideia é a de uma "boneca russa": cada decorador **tem a mesma interface** do objeto que envolve,
faz a sua parte e **delega** para o de dentro. Como todos são `Tarifa`, dá para empilhar em qualquer
quantidade e ordem.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF             | Classe                                                          |
|-----------------------|-----------------------------------------------------------------|
| **Component**         | `tarifa/Tarifa`                                                 |
| **ConcreteComponent** | `tarifa/TarifaBase`                                             |
| **Decorator**         | `tarifa/adicional/AdicionalDeTarifa`, abstrato e com referência para a `Tarifa` envolvida |
| **ConcreteDecorator** | `AdicionalPedagio`, `AdicionalPet`, `TarifaDinamica`, `AdicionalNoturno` (nova demanda) |

Montagem (de dentro para fora):

```java
Tarifa tarifa = new TarifaDinamica(
                    new AdicionalPet(
                        new AdicionalPedagio(
                            new TarifaBase(corrida), new BigDecimal("6.40"))),
                    new BigDecimal("1.5"));
```

## Diagrama (`depois`)

```mermaid
classDiagram
    class Tarifa {
        <<interface>>
        +valor() BigDecimal
        +itensDoRecibo() List~String~
    }
    class TarifaBase {
        -Corrida corrida
    }
    class AdicionalDeTarifa {
        <<abstract>>
        #Tarifa envolvida
    }
    Tarifa <|.. TarifaBase
    Tarifa <|.. AdicionalDeTarifa
    AdicionalDeTarifa o--> Tarifa : envolve
    AdicionalDeTarifa <|-- AdicionalPedagio
    AdicionalDeTarifa <|-- AdicionalPet
    AdicionalDeTarifa <|-- TarifaDinamica
    AdicionalDeTarifa <|-- AdicionalNoturno
```

## Antes x Depois

| Critério          | Antes                                          | Depois                                     |
|-------------------|------------------------------------------------|--------------------------------------------|
| Assinatura        | 1 parâmetro por adicional                      | Fixa: `valor()` e `itensDoRecibo()`        |
| Novo adicional    | Mais um `if` e mais um parâmetro em todas as chamadas | Nova classe decoradora              |
| Combinações       | Só as que o `if` prevê, em ordem fixa          | Qualquer pilha, definida em runtime        |
| Testabilidade     | Só o método inteiro                            | Cada decorador sozinho, sobre uma tarifa fake |

## Decorator x Herança x Strategy

- Com **herança** seriam necessárias classes como `CorridaComPetEPedagio`, `CorridaComPetEDinamica`…, ou
  seja, uma explosão combinatória.
- A **Strategy** troca o *miolo* do algoritmo. O **Decorator** acrescenta camadas *em volta* dele,
  mantendo a interface.

## Quando NÃO usar

- Se a **ordem** dos decoradores importa (aqui importa: a dinâmica multiplica o que veio antes), o
  cliente precisa saber montar a pilha certa. Considere uma fábrica ou um Builder para isso.
- Muitas camadas pequenas dificultam o debug (stack traces profundos, `equals`/identidade confusos).
- Se as opções são fixas e poucas, um objeto de configuração simples pode bastar.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.decorator.**'
```
