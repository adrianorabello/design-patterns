# Template Method

> **Intenção (GoF):** definir o **esqueleto de um algoritmo** em uma operação, postergando alguns passos
> para as subclasses. O Template Method permite que subclasses **redefinam certos passos** de um
> algoritmo **sem mudar sua estrutura**.

É o "Princípio de Hollywood": *"não nos chame, nós chamamos você"*. A superclasse controla o fluxo e chama
as subclasses nos pontos certos.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF           | Classe / método                                                          |
|---------------------|--------------------------------------------------------------------------|
| **AbstractClass**   | `onboarding/OnboardingDeEntregador`                                      |
| **Template method** | `executar(Candidato)`, que é `final` e define ordem e regras de interrupção |
| **Primitive operations** (abstratas) | `validarHabilitacao`, `anoMinimoDoVeiculo`, `raioDeAtuacaoKm` |
| **Hook** (opcional, com padrão)      | `exigeVistoria()`: `true` por padrão                     |
| **Passos comuns** (concretos)        | `checarAntecedentes`, `ativar`                           |
| **ConcreteClass**   | `OnboardingDeCarro`, `OnboardingDeMoto`, `OnboardingDeBicicleta` (nova demanda) |

## Diagrama (`depois`)

```mermaid
classDiagram
    class OnboardingDeEntregador {
        <<abstract>>
        +executar(Candidato) ResultadoDoOnboarding  «final»
        #validarHabilitacao(Candidato) Optional~String~  «abstract»
        #anoMinimoDoVeiculo() int  «abstract»
        #raioDeAtuacaoKm() int  «abstract»
        #exigeVistoria() boolean  «hook»
        -checarAntecedentes(Candidato)
        -ativar()
    }
    OnboardingDeEntregador <|-- OnboardingDeCarro
    OnboardingDeEntregador <|-- OnboardingDeMoto
    OnboardingDeEntregador <|-- OnboardingDeBicicleta
```

## Antes x Depois

| Critério            | Antes                                 | Depois                                     |
|---------------------|---------------------------------------|--------------------------------------------|
| Etapas comuns       | Copiadas em cada fluxo                | Escritas uma vez na superclasse            |
| Ordem das etapas    | Cada classe pode divergir             | Garantida pelo método `final`              |
| Novo veículo        | Copiar o processo inteiro             | Subclasse com 3 ou 4 métodos curtos        |
| Etapa opcional      | `if` dentro de uma cópia              | *Hook* com padrão, sobrescrito se preciso  |

## Template Method x Strategy

- **Template Method** varia *partes* de um algoritmo por **herança**, e a decisão é tomada na compilação.
- **Strategy** varia o algoritmo *inteiro* por **composição**, e a troca acontece em tempo de execução.
- Se as subclasses começarem a se multiplicar por combinações (carro **e** noturno **e**…), migre para Strategy.

## Quando NÃO usar

- Quando os fluxos **não** compartilham estrutura: forçar um esqueleto comum gera *hooks* vazios demais.
- Herança acopla forte: mudar a assinatura de um passo abstrato quebra todas as subclasses.
- Se você precisa trocar o comportamento em runtime, use composição (Strategy).

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.templatemethod.**'
```
