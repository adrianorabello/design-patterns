# Memento

> **Intenção (GoF):** **sem violar o encapsulamento**, capturar e externalizar o estado interno de um
> objeto, de modo que ele possa ser **restaurado** a esse estado mais tarde.

A palavra-chave é *sem violar o encapsulamento*: quem guarda o snapshot (o histórico) **não consegue
ler nem alterar** o que está dentro dele. Só o objeto que o criou sabe abri-lo.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF      | Classe                                                                     |
|----------------|----------------------------------------------------------------------------|
| **Originator** | `domain/ConfiguracaoDoCarro`, que cria (`salvar()`) e consome (`restaurar()`) mementos |
| **Memento**    | `domain/ConfiguracaoDoCarro.Memento`, classe aninhada com campos e construtor **privados** |
| **Caretaker**  | `application/HistoricoDeVersoes`, que guarda mementos por nome e **nunca** olha dentro |

Em Java, a classe externa enxerga os membros privados da classe aninhada. Por isso, só a
`ConfiguracaoDoCarro` lê o `Memento`, e para o resto do mundo ele é uma "caixa-preta". Esse é o
equivalente às *interfaces larga e estreita* do GoF.

## Diagrama (`depois`)

```mermaid
classDiagram
    class ConfiguracaoDoCarro {
        -Cor cor
        -Motor motor
        -Set~Opcional~ opcionais
        -Rodas rodas
        +salvar() Memento
        +restaurar(Memento)
        +preco() BigDecimal
    }
    class Memento {
        -Cor cor
        -Motor motor
        -Set~Opcional~ opcionais
        -Rodas rodas
        -Memento(...)
    }
    class HistoricoDeVersoes {
        -Map~String, Memento~ versoes
        +salvar(nome)
        +restaurar(nome)
    }
    ConfiguracaoDoCarro ..> Memento : cria / lê
    ConfiguracaoDoCarro +-- Memento
    HistoricoDeVersoes o--> Memento : guarda (opaco)
    HistoricoDeVersoes --> ConfiguracaoDoCarro
```

## Antes x Depois

| Critério                       | Antes                                          | Depois                                     |
|--------------------------------|------------------------------------------------|--------------------------------------------|
| Encapsulamento                 | Setters públicos de todo o estado              | Estado privado; só métodos de negócio      |
| Regras de negócio              | Contornáveis por setters                       | Sempre aplicadas                           |
| Quem conhece os campos         | Configuração, cópia e histórico                | Só a configuração                          |
| Campo novo (rodas)             | 3 classes alteradas                            | 1 classe (`ConfiguracaoDoCarro`)           |
| Cópia profunda                 | Responsabilidade do histórico                  | Feita pelo dono do estado                  |

## Memento x Command x Prototype

- O **Command** pode usar Memento para desfazer: o comando guarda o memento antes de executar.
- O **Prototype** copia o objeto **inteiro** (um novo objeto vivo). O **Memento** é só um snapshot de
  estado, **opaco** e sem comportamento.

## Quando NÃO usar

- Estados grandes salvos com frequência consomem muita memória. Considere guardar diferenças (*diff*) ou limitar o histórico.
- Se o objeto já é **imutável**, guardar a própria instância já resolve.
- Em linguagens sem controle de acesso fino, o "opaco" vira só convenção.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.memento.**'
```
