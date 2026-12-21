# Flyweight

> **Intenção (GoF):** usar **compartilhamento** para suportar eficientemente **grandes quantidades** de
> objetos de granularidade fina.

O truque é dividir o estado do objeto em duas partes:

- **Intrínseco**: igual para muitos objetos, imutável e **compartilhado**. Aqui: nome do setor, preço, cor e imagem.
- **Extrínseco**: único de cada objeto, guardado **fora** do flyweight e passado a ele quando necessário. Aqui: fila, número e ocupado.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF            | Classe                                                                |
|----------------------|-----------------------------------------------------------------------|
| **Flyweight**        | `domain/Setor`, um `record` imutável com o estado intrínseco           |
| **FlyweightFactory** | `domain/FabricaDeSetores`, que faz cache por nome e devolve sempre a mesma instância |
| **Context**          | `domain/Assento`, com o estado extrínseco e uma referência ao `Setor`  |
| **Client**           | `domain/MapaDoEstadio`                                                 |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Setor {
        <<record, imutável>>
        +String nome
        +BigDecimal preco
        +String cor
        +byte[] imagemDaVisao
        +desenhar(fila, numero, ocupado) String
    }
    class FabricaDeSetores {
        -Map~String, Setor~ cache
        +obter(nome, preco, cor) Setor
    }
    class Assento {
        -String fila
        -int numero
        -boolean ocupado
        -Setor setor
    }
    class MapaDoEstadio {
        +adicionarFileira(...)
        +reservar(fila, numero) BigDecimal
        +desenhar(fila) List~String~
    }
    MapaDoEstadio --> FabricaDeSetores
    MapaDoEstadio o--> "*" Assento
    Assento --> "1" Setor : compartilhado
    FabricaDeSetores o--> Setor : cache
```

## Antes x Depois (1.300 assentos, 2 setores)

| Critério                    | Antes            | Depois       |
|-----------------------------|------------------|--------------|
| Leituras de imagem          | 1.300            | 2            |
| Bytes de imagem em memória  | ~5,3 MB          | 8 KB         |
| Objetos com dados de setor  | 1.300            | 2            |
| 80 mil assentos             | ~320 MB          | 16 KB (4 setores) |

## Cuidados

- O flyweight **precisa ser imutável**. Se alguém alterar o preço de um `Setor`, todos os assentos que
  o compartilham mudam juntos (o que pode ser desejável, mas precisa ser intencional).
- `Setor` é um `record` com `byte[]`. Como o array não pode ser congelado, ele nunca é exposto para
  escrita fora da fábrica.
- Exemplos do próprio Java: `Integer.valueOf(-128..127)`, `String.intern()`, `Boolean.TRUE`.

## Quando NÃO usar

- Poucos objetos: a economia não paga a complexidade de separar o estado.
- Quando quase todo o estado é extrínseco, não sobra nada para compartilhar.
- Se o cálculo do estado extrínseco for caro, você troca memória por CPU. Meça antes.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.flyweight.**'
```
