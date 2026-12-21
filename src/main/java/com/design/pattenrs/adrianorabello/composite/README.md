# Composite

> **Intenção (GoF):** compor objetos em **estruturas de árvore** para representar hierarquias
> parte-todo. O Composite permite que o cliente trate **objetos individuais e composições de forma
> uniforme**.

Sempre que a frase "um X pode conter Y **ou outros X**" aparece (pastas e arquivos, menus e itens,
kits e produtos, departamentos e pessoas), o Composite é candidato.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF     | Classe                                                         |
|---------------|----------------------------------------------------------------|
| **Component** | `domain/UnidadeOrganizacional`, a interface comum              |
| **Leaf**      | `domain/Funcionario`, `domain/PrestadorPj` (nova demanda)      |
| **Composite** | `domain/Departamento`, que guarda `List<UnidadeOrganizacional>` e delega |
| **Client**    | Quem chama `custoMensal()` em qualquer nó (os testes)          |

## Diagrama (`depois`)

```mermaid
classDiagram
    class UnidadeOrganizacional {
        <<interface>>
        +nome() String
        +custoMensal() BigDecimal
        +quantidadeDePessoas() int
        +organograma(int nivel) List~String~
    }
    class Funcionario
    class PrestadorPj
    class Departamento {
        -List~UnidadeOrganizacional~ membros
        +adicionar(UnidadeOrganizacional) Departamento
    }
    UnidadeOrganizacional <|.. Funcionario
    UnidadeOrganizacional <|.. PrestadorPj
    UnidadeOrganizacional <|.. Departamento
    Departamento o--> "*" UnidadeOrganizacional : membros
```

## Antes x Depois

| Critério              | Antes                                            | Depois                                      |
|-----------------------|--------------------------------------------------|---------------------------------------------|
| Tratamento do cliente | Funcionário ≠ departamento                       | Tudo é `UnidadeOrganizacional`              |
| Recursão              | Repetida em cada método do serviço               | Natural: cada nó delega aos filhos          |
| Novo tipo de membro   | Nova lista e 3 métodos alterados                 | Nova folha, nada mais muda                  |
| Nova operação         | Mais um loop duplo                               | Um método na interface, implementado por nó |

## Decisão de design: transparência x segurança

O GoF discute onde declarar `adicionar()`. Aqui ele está **só no `Departamento`** (segurança): uma
folha nunca recebe filhos. O preço é que o cliente precisa saber que tem um `Departamento` para montar a
árvore, mas **consultar** a árvore é totalmente uniforme.

## Quando NÃO usar

- Se a hierarquia tem **profundidade fixa** (sempre empresa → área → pessoa), classes específicas por
  nível podem ser mais claras.
- Se folhas e composições têm comportamentos muito diferentes, forçar uma interface comum gera métodos
  "vazios" ou que lançam exceção.
- Muitas operações novas sobre a árvore? Considere combinar com **Visitor**, para não inchar a interface.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.composite.**'
```
