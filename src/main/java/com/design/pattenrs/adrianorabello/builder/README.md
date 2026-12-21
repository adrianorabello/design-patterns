# Builder

> **Intenção (GoF):** separar a **construção** de um objeto complexo da sua **representação**, de modo
> que o mesmo processo de construção possa criar diferentes representações.

No Java do dia a dia, o Builder é usado principalmente para **objetos com muitos parâmetros opcionais**
(o "Builder do Effective Java"): ele troca construtores telescópicos por uma API fluente, legível e
validada.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF           | Classe                                                                 |
|---------------------|------------------------------------------------------------------------|
| **Product**         | `domain/Apolice`, imutável e com construtor `private`                  |
| **Builder**         | `domain/Apolice.Builder`, com métodos `comColisao()`, `comRoubo()`, `build()` |
| **Director**        | `application/PacotesDeSeguro`, que sabe a "receita" dos pacotes Básico e Completo |
| **Client**          | Quem chama `Apolice.builder(...)` ou `PacotesDeSeguro` (os testes)     |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Apolice {
        -String segurado
        -String placa
        -BigDecimal valorDoVeiculo
        -boolean colisao
        -boolean roubo
        -BigDecimal limiteTerceiros
        -int diasCarroReserva
        -boolean assistencia24h
        -boolean vidros
        -int classeDeBonus
        -Apolice(Builder)
        +builder(segurado, placa, valor)$ Builder
        +premioAnual() BigDecimal
    }
    class Builder {
        +comColisao() Builder
        +comRoubo() Builder
        +comTerceiros(BigDecimal) Builder
        +comCarroReserva(int) Builder
        +comAssistencia24h() Builder
        +comVidros() Builder
        +comClasseDeBonus(int) Builder
        +build() Apolice
    }
    class PacotesDeSeguro {
        +basico(segurado, placa, valor) Builder
        +completo(segurado, placa, valor) Builder
    }
    Apolice +-- Builder
    Builder ..> Apolice : cria
    PacotesDeSeguro ..> Builder : dirige
```

## Antes x Depois

| Critério        | Antes                                          | Depois                                          |
|-----------------|------------------------------------------------|-------------------------------------------------|
| Legibilidade    | `new Apolice(..., true, false, null, 7, true, 3)` | `.comColisao().comCarroReserva(7).build()`   |
| Erros de ordem  | Trocar dois `boolean` compila                  | Cada opção tem nome, então não há ordem         |
| Nova cobertura  | Novo construtor e todas as chamadas mudam      | Um método novo no Builder                       |
| Validação       | Misturada ao construtor gigante                | Centralizada em `build()`                       |
| Imutabilidade   | Sim, mas à custa de construtores ilegíveis     | Sim, e com API legível                          |

## Quando NÃO usar

- Objetos com 2 ou 3 campos obrigatórios: um construtor ou um `record` resolve.
- Quando o objeto precisa mesmo ser mutável e configurado aos poucos, com setters, o Builder vira cerimônia.
- Builder duplica a lista de campos (no produto e no builder). Lombok `@Builder` reduz esse custo, mas
  esconde a validação.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.builder.**'
```
