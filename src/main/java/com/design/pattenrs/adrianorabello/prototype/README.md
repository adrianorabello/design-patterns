# Prototype

> **Intenção (GoF):** especificar os tipos de objetos a criar usando uma **instância-protótipo** e
> criar novos objetos **copiando** esse protótipo.

## Quando usar

- Criar o objeto do zero é caro ou trabalhoso, e já existe um "modelo" bem configurado para copiar.
- O código que copia **não deve conhecer a classe concreta** (um cruzeiro tem que continuar cruzeiro).
- A estrutura tem partes mutáveis (listas, objetos internos) e você precisa de uma **cópia profunda** confiável.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF              | Classe                                                            |
|------------------------|-------------------------------------------------------------------|
| **Prototype**          | `domain/PacoteDeViagem`, que declara `clonar()`                   |
| **ConcretePrototype**  | `PacoteDeViagem`, `PacoteCruzeiro`, `PacoteIntercambio` (nova demanda) |
| **Prototype Registry** | `application/CatalogoDePacotes`, que guarda modelos e devolve clones |
| **Client**             | Quem pede `criarProposta(...)` (os testes)                        |

### Por que não `Object.clone()`?

O `Cloneable` do Java tem problemas conhecidos (Effective Java, item 13): cópia rasa por padrão,
exceção checada e campos `final` difíceis de copiar. Aqui o `clonar()` usa um **construtor de cópia
protegido**: cada classe copia os próprios campos e chama `super(origem)` para o resto.

## Diagrama (`depois`)

```mermaid
classDiagram
    class PacoteDeViagem {
        #PacoteDeViagem(PacoteDeViagem origem)
        +clonar() PacoteDeViagem
        +precoTotal() BigDecimal
    }
    class PacoteCruzeiro {
        -String cabine
        +clonar() PacoteCruzeiro
    }
    class PacoteIntercambio {
        -String escola
        -String curso
        -BigDecimal valorDoCurso
        +clonar() PacoteIntercambio
    }
    class CatalogoDePacotes {
        -Map~String, PacoteDeViagem~ modelos
        +registrar(PacoteDeViagem)
        +criarProposta(nome, cliente) PacoteDeViagem
    }
    PacoteDeViagem <|-- PacoteCruzeiro
    PacoteDeViagem <|-- PacoteIntercambio
    CatalogoDePacotes o-- PacoteDeViagem : protótipos
```

## Antes x Depois

| Critério          | Antes                                                 | Depois                                 |
|-------------------|-------------------------------------------------------|----------------------------------------|
| Quem copia        | O catálogo, por fora e via getters/setters            | O próprio objeto (`clonar()`)          |
| Encapsulamento    | Setters públicos só para permitir a cópia             | Construtor de cópia `protected`        |
| Novo tipo         | Mais um `instanceof` no catálogo                      | Subclasse sobrescreve `clonar()`       |
| Cópia profunda    | Depende de quem escreve o `copiar()` lembrar          | Fica junto dos campos, em um lugar só  |

## Quando NÃO usar

- Objetos simples e baratos de construir: um construtor ou Builder é mais direto.
- Grafos com referências circulares tornam a cópia profunda difícil e propensa a erro.
- Se o objeto é imutável, não precisa clonar: basta compartilhar a instância.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.prototype.**'
```
