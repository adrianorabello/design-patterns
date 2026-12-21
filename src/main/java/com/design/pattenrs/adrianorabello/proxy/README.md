# Proxy

> **Intenção (GoF):** fornecer um **substituto** (*surrogate*) ou representante de outro objeto para
> **controlar o acesso** a ele.

O cliente acha que fala com o objeto real, porque a interface é a mesma, mas no meio existe um "porteiro"
que decide **se**, **quando** e **como** o objeto real é usado.

Tipos clássicos de Proxy:

| Tipo            | Controla…                              | Neste exemplo                     |
|-----------------|----------------------------------------|-----------------------------------|
| **Proteção**    | quem pode acessar                      | `ProntuarioProxy` checa o perfil  |
| **Virtual**     | quando o objeto caro é criado (lazy)   | `ProntuarioProxy` cria o real só no 1º uso permitido |
| **Remoto**      | acesso a um objeto em outro processo   | (ex.: clientes RMI/gRPC)          |
| **Smart reference / logging** | ações extras em cada acesso | `ProntuarioAuditadoProxy` (nova demanda) |

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF       | Classe                                              |
|-----------------|-----------------------------------------------------|
| **Subject**     | `domain/Prontuario`                                 |
| **RealSubject** | `domain/ProntuarioReal`, caro para criar porque carrega os exames |
| **Proxy**       | `domain/ProntuarioProxy` (proteção + virtual), `domain/ProntuarioAuditadoProxy` (auditoria) |
| **Client**      | `application/ServicoDeProntuario`, que entrega o proxy no lugar do real |

## Diagrama (`depois`)

```mermaid
classDiagram
    class Prontuario {
        <<interface>>
        +paciente() String
        +alergias() List~String~
        +exames() List~Exame~
    }
    class ProntuarioReal
    class ProntuarioProxy {
        -Usuario usuario
        -ProntuarioReal real  (lazy)
    }
    class ProntuarioAuditadoProxy {
        -Prontuario alvo
        -RegistroDeAuditoria auditoria
    }
    Prontuario <|.. ProntuarioReal
    Prontuario <|.. ProntuarioProxy
    Prontuario <|.. ProntuarioAuditadoProxy
    ProntuarioProxy --> ProntuarioReal : cria sob demanda
    ProntuarioAuditadoProxy --> Prontuario : envolve
```

## Antes x Depois

| Critério                    | Antes                                   | Depois                                |
|-----------------------------|-----------------------------------------|---------------------------------------|
| Regra de acesso             | `if` repetido em cada método do serviço | Um lugar só: o proxy de proteção      |
| Carga do prontuário         | A cada consulta                         | Uma vez, no 1º acesso permitido       |
| Acesso negado               | Não carrega (quando lembram do `if`)    | Nunca carrega, por construção         |
| Auditoria (nova demanda)    | Alterar todos os métodos                | Novo proxy envolvendo o existente     |
| Classe real                 | Mistura tudo                            | `ProntuarioReal` só sabe ser prontuário |

## Proxy x Decorator

A estrutura é quase idêntica (mesma interface + referência ao objeto envolvido). A diferença é a
**intenção**: o Decorator **acrescenta comportamento** e é montado pelo cliente; o Proxy **controla o
acesso** e muitas vezes **gerencia o ciclo de vida** do objeto real (aqui, o cliente nem vê o
`ProntuarioReal`). Spring AOP (`@Transactional`, `@Cacheable`, `@PreAuthorize`) é Proxy na prática.

## Quando NÃO usar

- Se o objeto real é barato e não tem regra de acesso, o proxy só acrescenta indireção.
- Proxies empilhados demais dificultam entender **quem** bloqueou ou alterou uma chamada.
- O cache do proxy virtual pode servir dados **desatualizados**. Defina por quanto tempo o proxy vive (aqui, uma consulta).

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.proxy.**'
```
