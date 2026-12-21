# Mediator

> **Intenção (GoF):** definir um objeto que **encapsula como um conjunto de objetos interage**. O
> Mediator promove o acoplamento fraco ao evitar que os objetos se refiram **explicitamente uns aos
> outros**, permitindo variar suas interações independentemente.

O exemplo clássico é real: aviões **não conversam entre si** para decidir quem pousa, todos falam com a
**torre**. Uma malha N×N vira uma estrela com N ligações.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF            | Classe                                                                 |
|----------------------|------------------------------------------------------------------------|
| **Mediator**         | `torre/TorreDeControle`                                                |
| **ConcreteMediator** | `torre/TorreDePistaUnica`, `torre/TorreDeVariasPistas` (nova demanda)  |
| **Colleague**        | `domain/Aeronave`, que só conhece a `TorreDeControle`                  |

## Diagrama (`depois`)

```mermaid
classDiagram
    class TorreDeControle {
        <<interface>>
        +solicitarPouso(Aeronave)
        +solicitarDecolagem(Aeronave)
        +pistaLiberada(Aeronave)
    }
    class TorreDePistaUnica {
        -Aeronave naPista
        -Deque~Aeronave~ filaDePouso
        -Deque~Aeronave~ filaDeDecolagem
    }
    class TorreDeVariasPistas {
        -int pistas
        -Set~Aeronave~ naPista
    }
    class Aeronave {
        -TorreDeControle torre
        +solicitarPouso()
        +solicitarDecolagem()
        +liberarPista()
    }
    TorreDeControle <|.. TorreDePistaUnica
    TorreDeControle <|.. TorreDeVariasPistas
    Aeronave --> TorreDeControle : avisa
    TorreDePistaUnica --> Aeronave : autoriza / põe em espera
```

Interação no `antes` (malha) x `depois` (estrela):

```mermaid
flowchart LR
    subgraph antes
        A1((A)) --- B1((B)); A1 --- C1((C)); A1 --- D1((D)); B1 --- C1; B1 --- D1; C1 --- D1
    end
    subgraph depois
        T{{Torre}} --- A2((A)); T --- B2((B)); T --- C2((C)); T --- D2((D))
    end
```

## Antes x Depois

| Critério               | Antes                                       | Depois                                   |
|------------------------|---------------------------------------------|------------------------------------------|
| Quem a aeronave conhece| Todas as outras aeronaves                   | Só a torre                               |
| Regra de coordenação   | Espalhada dentro de cada `Aeronave`         | Centralizada no mediador                 |
| Alterar estado alheio  | Uma aeronave muda o estado da outra         | Só a torre autoriza                      |
| Segunda pista          | Reescrever a lógica dentro de `Aeronave`    | Trocar o mediador                        |

## Mediator x Observer x Facade

- **Observer**: comunicação **um-para-muitos** por notificação; os observadores não coordenam entre si.
- **Mediator**: coordena uma interação **muitos-para-muitos**, com regra de negócio no meio. Muitas vezes
  é implementado *usando* eventos.
- **Facade**: os subsistemas **não sabem** que a fachada existe. No Mediator, os colegas **conversam** com ele.

## Quando NÃO usar

- Com 2 ou 3 objetos de interação simples, o mediador só acrescenta uma camada.
- Cuidado com o mediador "objeto deus": ao concentrar tudo, ele pode virar o novo ponto de acoplamento.
  Divida por contexto (uma torre por aeroporto, não uma para o país inteiro).

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.mediator.**'
```
