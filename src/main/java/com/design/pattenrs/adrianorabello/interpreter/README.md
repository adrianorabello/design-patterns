# Interpreter

> **Intenção (GoF):** dada uma linguagem, definir uma representação para a sua **gramática** junto com
> um **interpretador** que usa essa representação para interpretar sentenças da linguagem.

Cada **regra da gramática vira uma classe**. Uma sentença (`total >= 100 E categoria = X`) vira uma
**árvore sintática abstrata (AST)** dessas classes, e interpretar é chamar `interpretar(contexto)` na
raiz: cada nó resolve a sua parte e delega aos filhos.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF                   | Classe                                                         |
|-----------------------------|----------------------------------------------------------------|
| **AbstractExpression**      | `regra/Expressao`                                              |
| **TerminalExpression**      | `regra/Comparacao` (`campo operador valor`)                    |
| **NonterminalExpression**   | `regra/ExpressaoE`, `regra/ExpressaoOu`, `regra/ExpressaoNao` (nova demanda) |
| **Context**                 | `domain/Carrinho`, com os valores das variáveis                |
| **Client** (monta a AST)    | `regra/AnalisadorDeRegras` (parser) e `application/ValidadorDeCupom` |

> O GoF **não** define como montar a árvore. O parser (`AnalisadorDeRegras`) é um complemento comum. O
> padrão em si está nas classes de expressão.

## AST de `cliente = VIP OU total > 500 E itens >= 3`

```mermaid
flowchart TD
    OU[ExpressaoOu] --> C1["Comparacao<br/>cliente = VIP"]
    OU --> E[ExpressaoE]
    E --> C2["Comparacao<br/>total > 500"]
    E --> C3["Comparacao<br/>itens >= 3"]
```

## Diagrama de classes (`depois`)

```mermaid
classDiagram
    class Expressao {
        <<interface>>
        +interpretar(Carrinho) boolean
    }
    class Comparacao {
        -Campo campo
        -String operador
        -String valor
    }
    class ExpressaoE {
        -Expressao esquerda
        -Expressao direita
    }
    class ExpressaoOu {
        -Expressao esquerda
        -Expressao direita
    }
    class ExpressaoNao {
        -Expressao negada
    }
    Expressao <|.. Comparacao
    Expressao <|.. ExpressaoE
    Expressao <|.. ExpressaoOu
    Expressao <|.. ExpressaoNao
    ExpressaoE o--> Expressao
    ExpressaoOu o--> Expressao
    ExpressaoNao o--> Expressao
    AnalisadorDeRegras ..> Expressao : cria a árvore
```

## Antes x Depois

| Critério               | Antes                                   | Depois                                   |
|------------------------|-----------------------------------------|------------------------------------------|
| Representação da regra | `String`, re-analisada a cada uso       | Árvore de objetos, analisada 1 vez (cache) |
| Precedência            | Implícita na ordem dos `split`          | Explícita na gramática do parser         |
| Novo operador (`NAO`)  | Mexer em `split` e `switch` no meio do método | Nova classe + 1 regra no parser    |
| Testabilidade          | Só via texto                            | Árvores montadas à mão, nó a nó          |

## Quando NÃO usar

- Gramáticas **grandes ou complexas**: uma classe por regra explode. Use um gerador de parser (ANTLR)
  ou uma linguagem de expressão pronta (SpEL, MVEL, JEXL, CEL).
- Quando desempenho é crítico, interpretar árvores é mais lento que código compilado.
- Se as regras mudam pouco e quem escreve são desenvolvedores, código Java (Strategy/Specification) é mais simples.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.interpreter.**'
```
