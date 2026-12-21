# Facade

> **Intenção (GoF):** fornecer uma **interface unificada** para um conjunto de interfaces de um
> subsistema. A Facade define uma interface de nível mais alto que torna o subsistema **mais fácil de usar**.

É o "balcão de atendimento": o cliente faz um pedido simples ("abrir conta") e não precisa saber quantos
departamentos trabalham por trás nem em que ordem.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF               | Classe                                                                 |
|-------------------------|------------------------------------------------------------------------|
| **Facade**              | `facade/AberturaDeContaFacade`                                         |
| **Subsystem classes**   | `infra/BureauDeCredito`, `infra/CoreBancario`, `infra/EmissorDeCartao`, `infra/NotificadorDeEmail`, `infra/DiretorioPix` (nova demanda) |
| **Clients**             | `canal/AppMobile`, `canal/InternetBanking`                             |

Os subsistemas **continuam públicos**: a fachada não os proíbe, só oferece um caminho simples para o
caso comum. Quem precisa de algo específico (por exemplo, consultar só o score) ainda pode usá-los direto.

## Diagrama (`depois`)

```mermaid
classDiagram
    class AppMobile
    class InternetBanking
    class AberturaDeContaFacade {
        +abrirConta(SolicitacaoDeConta) ContaAberta
    }
    class BureauDeCredito
    class CoreBancario
    class EmissorDeCartao
    class NotificadorDeEmail
    class DiretorioPix
    AppMobile --> AberturaDeContaFacade
    InternetBanking --> AberturaDeContaFacade
    AberturaDeContaFacade --> BureauDeCredito
    AberturaDeContaFacade --> CoreBancario
    AberturaDeContaFacade --> EmissorDeCartao
    AberturaDeContaFacade --> NotificadorDeEmail
    AberturaDeContaFacade --> DiretorioPix
```

## Antes x Depois

| Critério                 | Antes                                   | Depois                                  |
|--------------------------|-----------------------------------------|-----------------------------------------|
| Dependências por canal   | 4 subsistemas                           | 1 fachada                               |
| Orquestração             | Copiada em cada canal                   | Em um único lugar                       |
| Nova etapa (PIX)         | Alterar todos os canais                 | Uma linha na fachada                    |
| Novo canal               | Copiar a orquestração inteira           | Chamar `abrirConta(...)`                |

## Facade x Adapter x Mediator

- **Adapter** faz uma interface **existente** se encaixar em outra. **Facade** cria uma interface **nova e mais simples**.
- **Mediator** coordena objetos que **conversam entre si** (e eles conhecem o mediador). Na **Facade**, os
  subsistemas **não sabem** que a fachada existe.

## Quando NÃO usar

- Se só existe **um** cliente e ele usa o subsistema de forma simples, a fachada é uma camada a mais.
- Cuidado com a fachada "objeto deus": se ela acumula regras de negócio de áreas diferentes, divida em
  fachadas por caso de uso.
- Não use a fachada para esconder um design ruim do subsistema que deveria ser corrigido.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.facade.**'
```
