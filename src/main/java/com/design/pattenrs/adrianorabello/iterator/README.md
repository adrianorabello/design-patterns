# Iterator

> **Intenção (GoF):** fornecer um meio de **acessar sequencialmente** os elementos de um objeto agregado
> **sem expor sua representação** subjacente.

Em Java, o padrão já vem pronto na linguagem: `java.lang.Iterable` (o agregado) e `java.util.Iterator`
(o iterador), e o `for-each` funciona com qualquer `Iterable`. O valor do padrão está em **criar
iteradores próprios** para percursos de domínio (aleatório, filtrado, intercalado…) sem abrir as
entranhas da coleção.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF              | Classe                                                                 |
|------------------------|------------------------------------------------------------------------|
| **Iterator**           | `java.util.Iterator<Musica>`                                           |
| **ConcreteIterator**   | `iteracao/IteradorSequencial`, `IteradorAleatorio`, `IteradorNaoOuvidas`, `IteradorIntercalandoArtistas` (nova demanda) |
| **Aggregate**          | `java.lang.Iterable<Musica>`                                           |
| **ConcreteAggregate**  | `domain/Playlist`, que esconde a estrutura interna e fabrica os iteradores |
| **Client**             | `application/Player`                                                   |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Iterable~Musica~ {
        <<interface>>
        +iterator() Iterator~Musica~
    }
    class Iterator~Musica~ {
        <<interface>>
        +hasNext() boolean
        +next() Musica
    }
    class Playlist {
        -List~Musica~ musicas  (privado!)
        +iterator() Iterator~Musica~
        +aleatoria(semente) Iterable~Musica~
        +naoOuvidas() Iterable~Musica~
        +intercalandoArtistas() Iterable~Musica~
    }
    Iterable <|.. Playlist
    Iterator <|.. IteradorSequencial
    Iterator <|.. IteradorAleatorio
    Iterator <|.. IteradorNaoOuvidas
    Iterator <|.. IteradorIntercalandoArtistas
    Playlist ..> IteradorSequencial : cria
    Player --> Playlist
```

## Antes x Depois

| Critério                  | Antes                                    | Depois                                   |
|---------------------------|------------------------------------------|------------------------------------------|
| Estrutura interna         | Exposta (`Musica[]` + contador)          | Privada; pode virar lista, banco ou stream |
| Lógica de percurso        | No cliente, com índices                  | Em iteradores reutilizáveis              |
| Novo modo (Rádio)         | Novo laço no `Player`                    | Novo iterador; `Player` igual            |
| Percursos simultâneos     | Difícil (índice compartilhado)           | Cada iterador guarda a própria posição   |

## Quando NÃO usar

- Para percorrer uma `List` simples em ordem, use o `for-each` ou `stream()`: não crie iterador próprio.
- Muitos percursos são só **filtro + ordenação**. Nesse caso, `Stream` pode ser mais expressivo que um iterador manual.
- Iteradores sobre coleções que mudam durante o percurso exigem uma política clara (*fail-fast*, cópia, *snapshot*).

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.iterator.**'
```
