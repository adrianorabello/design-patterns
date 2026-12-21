# Visitor

> **Intenção (GoF):** representar uma **operação a ser executada sobre os elementos de uma estrutura**
> de objetos. O Visitor permite definir uma **nova operação sem mudar as classes dos elementos** sobre os
> quais opera.

O truque é o **double dispatch**: `ativo.aceitar(visitante)` escolhe o tipo do ativo (1º despacho, por
polimorfismo), e dentro dele `visitante.visitar(this)` escolhe a sobrecarga certa do visitante (2º
despacho). Nenhum `instanceof` é necessário.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF           | Classe                                                                  |
|---------------------|-------------------------------------------------------------------------|
| **Visitor**         | `visitante/VisitanteDeAtivo<R>`, com `visitar(Acao)`, `visitar(Cdb)` e `visitar(FundoImobiliario)` |
| **ConcreteVisitor** | `CalculoDeValorDeMercado`, `CalculoDeRendimentoAnual`, `GeradorDeExtrato`, `ClassificacaoDeRisco` (nova demanda) |
| **Element**         | `domain/Ativo`, que declara `aceitar(VisitanteDeAtivo<R>)`              |
| **ConcreteElement** | `domain/Acao`, `domain/Cdb`, `domain/FundoImobiliario`                  |
| **ObjectStructure** | `domain/Carteira`, que percorre os ativos aplicando um visitante        |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Ativo {
        <<interface>>
        +aceitar(VisitanteDeAtivo~R~) R
    }
    class VisitanteDeAtivo~R~ {
        <<interface>>
        +visitar(Acao) R
        +visitar(Cdb) R
        +visitar(FundoImobiliario) R
    }
    Ativo <|.. Acao
    Ativo <|.. Cdb
    Ativo <|.. FundoImobiliario
    VisitanteDeAtivo <|.. CalculoDeValorDeMercado
    VisitanteDeAtivo <|.. CalculoDeRendimentoAnual
    VisitanteDeAtivo <|.. GeradorDeExtrato
    VisitanteDeAtivo <|.. ClassificacaoDeRisco
    Carteira o--> "*" Ativo
    Carteira ..> VisitanteDeAtivo : aplica
```

## Antes x Depois

| Critério              | Antes                                       | Depois                                      |
|-----------------------|---------------------------------------------|---------------------------------------------|
| Nova análise          | Mais uma cadeia de `instanceof` na Carteira | Novo visitante; ativos intactos             |
| Tipo esquecido        | Erro em runtime (`else` lança exceção)      | **Não compila** (método `visitar` faltando) |
| Coesão                | Todas as análises misturadas na Carteira    | Uma classe por análise                      |
| Novo **tipo** de ativo| Fácil: nova classe                          | Difícil: muda a interface e todos os visitantes |

> **O trade-off central:** o Visitor facilita **novas operações** e dificulta **novos tipos**. Use quando
> os tipos são estáveis e as operações mudam muito (como aqui).

## Visitor no Java moderno

Com `sealed interface Ativo permits Acao, Cdb, FundoImobiliario` e `switch` com *pattern matching*
(Java 21), o compilador também garante exaustividade:

```java
BigDecimal valor = switch (ativo) {
    case Acao a -> a.quantidade() * ...;
    case Cdb c -> c.valorAplicado();
    case FundoImobiliario f -> ...;
};
```

É uma alternativa "funcional" ao Visitor clássico, com menos cerimônia. O Visitor continua útil quando você
quer **agrupar** uma operação numa classe com estado (acumuladores) ou quando não pode selar a hierarquia.

## Quando NÃO usar

- Se novos **tipos** de elemento aparecem com frequência, cada um quebra todos os visitantes.
- Os visitantes muitas vezes precisam de getters públicos dos elementos, o que enfraquece o encapsulamento.
- Para 1 ou 2 operações simples, um método polimórfico no próprio elemento é mais direto.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.visitor.**'
```
