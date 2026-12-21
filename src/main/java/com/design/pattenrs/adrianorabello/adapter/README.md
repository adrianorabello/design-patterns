# Adapter

> **Intenção (GoF):** converter a interface de uma classe em **outra interface que o cliente espera**.
> O Adapter permite que classes com interfaces incompatíveis trabalhem juntas.

É o padrão da "tomada de viagem": o aparelho (nosso domínio) continua igual, a tomada (o SDK do
fornecedor) continua igual, e o adaptador fica no meio.

## Papéis do padrão neste exemplo (`depois`)

| Papel GoF   | Classe                                                                  |
|-------------|-------------------------------------------------------------------------|
| **Target**  | `domain/Transportadora`, a interface que o nosso código quer usar       |
| **Adaptee** | `infra/correios/CorreiosWebService`, `infra/loggi/LoggiClient`, `infra/transrapida/TransRapidaApi` |
| **Adapter** | `adapter/CorreiosAdapter`, `adapter/LoggiAdapter`, `adapter/TransRapidaAdapter` |
| **Client**  | `application/ServicoDeFrete`                                            |

Usamos o **Object Adapter** (por composição): o adapter recebe o SDK no construtor. A variante
*Class Adapter* (por herança) é menos flexível e, em Java, só funciona se o Adaptee não for `final`.

## Diagrama (`depois`)

```mermaid
classDiagram
    class Transportadora {
        <<interface>>
        +nome() String
        +cotar(Remessa) CotacaoDeFrete
    }
    class ServicoDeFrete {
        -List~Transportadora~ transportadoras
        +cotar(Remessa) List~CotacaoDeFrete~
        +maisBarata(Remessa) CotacaoDeFrete
    }
    class CorreiosAdapter
    class LoggiAdapter
    class TransRapidaAdapter
    class CorreiosWebService {
        +calcPrecoPrazo(int, int, int) String
    }
    class LoggiClient {
        +quote(LoggiRequest) LoggiQuote
    }
    class TransRapidaApi {
        +cotacao(String, long) RespostaTransRapida
    }
    ServicoDeFrete --> Transportadora
    Transportadora <|.. CorreiosAdapter
    Transportadora <|.. LoggiAdapter
    Transportadora <|.. TransRapidaAdapter
    CorreiosAdapter --> CorreiosWebService : adapta
    LoggiAdapter --> LoggiClient : adapta
    TransRapidaAdapter --> TransRapidaApi : adapta
```

## Antes x Depois

| Critério            | Antes                                         | Depois                                          |
|---------------------|-----------------------------------------------|-------------------------------------------------|
| Acoplamento         | Serviço conhece os 2 SDKs e seus formatos     | Serviço conhece só `Transportadora`             |
| Conversões          | Misturadas com a regra "mais barato"          | Isoladas, uma classe por fornecedor             |
| Nova transportadora | Edita o `cotar()`                             | Novo adapter, serviço intacto                   |
| Testabilidade       | Precisa dos SDKs reais                        | Um `Transportadora` fake numa lambda            |

## Adapter x Facade x Decorator

- **Adapter** muda a interface para uma que já existe e que o cliente espera.
- **Facade** cria uma interface **nova e mais simples** para um subsistema inteiro.
- **Decorator** mantém a **mesma** interface e acrescenta comportamento.

## Quando NÃO usar

- Se você controla as duas pontas, mude uma delas em vez de adaptar.
- Um único fornecedor que nunca vai mudar não precisa de interface: o adapter só acrescenta uma camada.
- Cuidado com adapters que crescem até virar "tradutores de regra de negócio". Eles devem só converter formatos.

## Como rodar

```bash
./mvnw test -Dtest='com.design.pattenrs.adrianorabello.adapter.**'
```
