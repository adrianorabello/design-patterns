# Abstract Factory

> **Intenção (GoF):** fornecer uma interface para criar **famílias de objetos relacionados ou
> dependentes** sem especificar suas classes concretas.

## Quando usar

- O sistema precisa trabalhar com **várias famílias** de produtos (aqui, uma família fiscal por país).
- Os produtos de uma família **precisam ser usados juntos**, e misturar famílias é um bug.
- Você quer trocar a família inteira de uma vez, só trocando a fábrica.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF           | Classe                                                                       |
|---------------------|------------------------------------------------------------------------------|
| **AbstractFactory** | `fabrica/FabricaFiscal`                                                      |
| **ConcreteFactory** | `FabricaFiscalBrasil`, `FabricaFiscalPortugal`, `FabricaFiscalMexico`        |
| **AbstractProduct** | `CalculadoraDeImposto`, `FormatadorDeMoeda`, `ModeloDeDocumento`             |
| **ConcreteProduct** | `CalculadoraIcms`, `FormatadorReal`, `ModeloNfe` (e equivalentes de PT e MX) |
| **Client**          | `application/ServicoDeFaturamento`                                           |

`fabrica/FabricasFiscais` é o único ponto que traduz `Pais` → fábrica. É a *composition root* do exemplo.

## Diagrama (`depois`)

```mermaid
classDiagram
    class FabricaFiscal {
        <<interface>>
        +criarCalculadoraDeImposto() CalculadoraDeImposto
        +criarFormatadorDeMoeda() FormatadorDeMoeda
        +criarModeloDeDocumento() ModeloDeDocumento
    }
    class CalculadoraDeImposto { <<interface>> }
    class FormatadorDeMoeda { <<interface>> }
    class ModeloDeDocumento { <<interface>> }
    class ServicoDeFaturamento {
        -FabricaFiscal fabrica
        +faturar(Venda) DocumentoFiscal
    }
    FabricaFiscal <|.. FabricaFiscalBrasil
    FabricaFiscal <|.. FabricaFiscalPortugal
    FabricaFiscal <|.. FabricaFiscalMexico
    CalculadoraDeImposto <|.. CalculadoraIcms
    CalculadoraDeImposto <|.. CalculadoraIvaPortugal
    CalculadoraDeImposto <|.. CalculadoraIvaMexico
    FormatadorDeMoeda <|.. FormatadorReal
    FormatadorDeMoeda <|.. FormatadorEuro
    FormatadorDeMoeda <|.. FormatadorPesoMexicano
    ModeloDeDocumento <|.. ModeloNfe
    ModeloDeDocumento <|.. ModeloFatura
    ModeloDeDocumento <|.. ModeloCfdi
    ServicoDeFaturamento --> FabricaFiscal
    FabricaFiscalBrasil ..> CalculadoraIcms : cria
    FabricaFiscalBrasil ..> FormatadorReal : cria
    FabricaFiscalBrasil ..> ModeloNfe : cria
```

## Antes x Depois

| Critério          | Antes                                             | Depois                                          |
|-------------------|---------------------------------------------------|-------------------------------------------------|
| Acoplamento       | Serviço conhece todas as regras de todos os países | Serviço conhece só `FabricaFiscal`             |
| Coerência         | 3 `switch` independentes, fácil misturar países   | A família vem inteira da mesma fábrica          |
| Novo país         | Edita enum e os 3 `switch` do serviço             | Cria nova fábrica e produtos, serviço intacto   |
| Testabilidade     | Só testa o serviço inteiro                        | Cada produto e cada fábrica testados sozinhos   |
| Nº de classes     | 4                                                 | 18 (mais classes, cada uma pequena e focada)    |

## Diferença para Factory Method

O Factory Method cria **um** produto por meio de herança. O Abstract Factory cria uma **família** de
produtos por meio de composição: o cliente recebe a fábrica pronta. Muitas vezes cada método de uma
Abstract Factory é, ele mesmo, um Factory Method.

## Quando NÃO usar

- Se existe só **um** produto variando, um Factory Method ou uma Strategy resolvem com menos classes.
- Adicionar um **novo tipo de produto** (por exemplo, um "calculador de frete fiscal") obriga a alterar
  a interface `FabricaFiscal` e **todas** as fábricas. O padrão facilita novas famílias, não novos produtos.
- Com 1 ou 2 países que nunca vão mudar, os `switch` podem ser suficientes.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.abstractfactory.**'
```
