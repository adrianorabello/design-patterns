# Bridge

> **Intenção (GoF):** desacoplar uma **abstração** da sua **implementação**, de modo que as duas possam
> variar independentemente.

O sinal de que o Bridge resolve é a **explosão de subclasses** com nome composto (`VendasCsv`,
`VendasMarkdown`, `EstoqueCsv`…): duas dimensões de variação presas na mesma hierarquia. O Bridge troca
"herdar dos dois eixos" por "**ter** um do outro" (composição).

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF                  | Classe                                                      |
|----------------------------|-------------------------------------------------------------|
| **Abstraction**            | `relatorio/Relatorio`, que guarda a referência para o formato (a "ponte") |
| **RefinedAbstraction**     | `relatorio/RelatorioDeVendas`, `relatorio/RelatorioDeEstoque` |
| **Implementor**            | `formato/FormatoDeRelatorio`                                |
| **ConcreteImplementor**    | `formato/FormatoCsv`, `formato/FormatoMarkdown`, `formato/FormatoHtml` (nova demanda) |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Relatorio {
        <<abstract>>
        #FormatoDeRelatorio formato
        +gerar() String
        #titulo() String
        #colunas() List~String~
        #linhas() List~List~String~~
        #rodape() String
    }
    class FormatoDeRelatorio {
        <<interface>>
        +titulo(String) String
        +cabecalho(List~String~) String
        +linha(List~String~) String
        +rodape(String) String
    }
    Relatorio o--> FormatoDeRelatorio : ponte
    Relatorio <|-- RelatorioDeVendas
    Relatorio <|-- RelatorioDeEstoque
    FormatoDeRelatorio <|.. FormatoCsv
    FormatoDeRelatorio <|.. FormatoMarkdown
    FormatoDeRelatorio <|.. FormatoHtml
```

Diagrama do `antes`, com herança nos dois eixos:

```mermaid
classDiagram
    RelatorioDeVendas <|-- RelatorioDeVendasCsv
    RelatorioDeVendas <|-- RelatorioDeVendasMarkdown
    RelatorioDeEstoque <|-- RelatorioDeEstoqueCsv
    RelatorioDeEstoque <|-- RelatorioDeEstoqueMarkdown
```

## Antes x Depois

| Critério                 | Antes                                  | Depois                              |
|--------------------------|----------------------------------------|-------------------------------------|
| Nº de classes de relatório | tipos × formatos (2 × 2 = 4)         | tipos + formatos (2 + 3 = 5)        |
| Novo formato (HTML)      | +1 classe **por tipo**                 | +1 classe                           |
| Duplicação               | CSV e Markdown repetidos em cada tipo  | Cada formato existe uma vez         |
| Troca em runtime         | Impossível, decidida na herança        | `new RelatorioDeVendas(vendas, formatoQualquer)` |

## Bridge x Strategy x Adapter

- O **Strategy** troca *um algoritmo* de um objeto. O **Bridge** é estrutural: separa *duas hierarquias*
  inteiras que crescem em paralelo (a parte "implementação" muitas vezes parece um Strategy).
- O **Adapter** é aplicado *depois* que o desenho existe, para encaixar interfaces incompatíveis. O
  **Bridge** é planejado *antes*, para que as duas hierarquias evoluam separadas.

## Quando NÃO usar

- Se só existe **uma** dimensão de variação, o Bridge é só indireção a mais.
- Se a "implementação" nunca vai mudar (só existe um formato), fique com uma classe simples.
- As operações primitivas do Implementor precisam ser bem escolhidas: se cada formato novo exigir um
  método novo na interface, a ponte vira gargalo.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.bridge.**'
```
