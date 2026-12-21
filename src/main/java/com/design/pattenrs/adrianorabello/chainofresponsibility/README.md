# Chain of Responsibility

> **Intenção (GoF):** evitar acoplar o remetente de uma requisição ao seu receptor, dando a **mais de
> um objeto** a chance de tratá-la. **Encadeia** os objetos receptores e passa a requisição ao longo da
> cadeia até que um deles a trate.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF            | Classe                                                              |
|----------------------|---------------------------------------------------------------------|
| **Handler**          | `aprovacao/EtapaDeAprovacao`, abstrata, com referência ao próximo e lógica de repasse |
| **ConcreteHandler**  | `ValidacaoDeComprovante`, `AprovacaoAutomatica`, `AprovacaoPorAlcada` (Gestor, Diretor, CFO), `PoliticaDeReembolso`, `VerificacaoDeCompliance` (nova demanda) |
| **Client**           | `application/ServicoDeReembolso`, que só conhece o **primeiro** elo |
| (montagem)           | `aprovacao/CadeiaDeAprovacao`, que define a ordem dos elos          |

## Diagrama (`depois`)

```mermaid
classDiagram
    class EtapaDeAprovacao {
        <<abstract>>
        -EtapaDeAprovacao proxima
        +seguidaDe(EtapaDeAprovacao) EtapaDeAprovacao
        +avaliar(SolicitacaoDeReembolso) Decisao
        #tentarDecidir(SolicitacaoDeReembolso) Optional~Decisao~
    }
    EtapaDeAprovacao <|-- ValidacaoDeComprovante
    EtapaDeAprovacao <|-- VerificacaoDeCompliance
    EtapaDeAprovacao <|-- AprovacaoAutomatica
    EtapaDeAprovacao <|-- AprovacaoPorAlcada
    EtapaDeAprovacao <|-- PoliticaDeReembolso
    EtapaDeAprovacao --> EtapaDeAprovacao : proxima
    ServicoDeReembolso --> EtapaDeAprovacao : primeiro elo
```

Fluxo da cadeia padrão com a nova demanda:

```mermaid
flowchart LR
    V[Validação] --> C[Compliance] --> A[Automática] --> G[Gestor] --> D[Diretor] --> F[CFO] --> P[Política]
```

## Antes x Depois

| Critério            | Antes                                   | Depois                                         |
|---------------------|-----------------------------------------|------------------------------------------------|
| Onde mora cada regra| Todas no mesmo método                   | Uma classe por etapa                           |
| Ordem               | Implícita na ordem dos `if`             | Explícita em `CadeiaDeAprovacao`               |
| Nova etapa          | Editar a escada de `if`                 | Nova classe + uma linha na montagem            |
| Fluxos alternativos | Copiar o método                         | Montar outra cadeia com os mesmos elos         |
| Testabilidade       | Só o fluxo inteiro                      | Cada elo sozinho                               |

## Variações

- **Pura (GoF)**: só um handler trata a requisição e a cadeia para ali (é o caso deste exemplo).
- **Pipeline/filtros**: *todos* os elos processam e repassam (filtros de Servlet, `HandlerInterceptor`
  do Spring, *middlewares*).

## Quando NÃO usar

- Se a ordem nunca muda e são 2 ou 3 regras, um `if` claro é mais legível.
- Uma cadeia mal montada pode deixar a requisição **sem tratamento**. Garanta um elo final (aqui, a
  `PoliticaDeReembolso`) ou lance exceção.
- Cadeias longas são difíceis de depurar. Registre (*log*) qual elo decidiu.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.chainofresponsibility.**'
```
