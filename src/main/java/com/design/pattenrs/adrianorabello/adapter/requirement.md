# Requirement: cotação de frete com várias transportadoras

## Contexto

O e-commerce **CasaFácil** mostra, no checkout, o frete de todas as transportadoras parceiras e destaca o
mais barato. Cada transportadora entrega uma **biblioteca (SDK) própria**, que não podemos alterar, e
cada uma fala uma "língua" diferente: CEP como número ou texto, peso em gramas ou quilos, preço em
centavos ou em reais, prazo em dias ou em horas.

## Requisitos

Nosso domínio trabalha com `Remessa(cepOrigem "00000-000", cepDestino "00000-000", pesoKg)` e devolve
`CotacaoDeFrete(transportadora, valor em R$ com 2 casas, prazoEmDias)`.

| Transportadora | SDK (não podemos mudar)                                                           |
|----------------|-----------------------------------------------------------------------------------|
| Correios       | `calcPrecoPrazo(int cepOrigem, int cepDestino, int pesoGramas)` → `"precoCentavos=1900;prazo=8"` |
| Loggi          | `quote(LoggiRequest(originZip, destinationZip, weightKg double))` → `LoggiQuote(priceInReais double, deliveryHours int)` |

- Prazo em horas vira dias arredondando **para cima** (`ceil(horas / 24)`).
- `maisBarata(remessa)` devolve a cotação de menor valor.
- CEP fora do formato `00000-000` ou peso ≤ 0 → `IllegalArgumentException`.

## Critérios de aceite

Remessa de 2 kg de `01001-000` para `20040-020` (regiões diferentes):

- Correios: **R$ 19,00 em 8 dias**.
- Loggi: **R$ 21,00 em 4 dias** (96 h).
- Mais barata: **Correios**.

## O problema no código `antes`

`antes/application/ServicoDeFrete#cotar` conversa **direto** com os dois SDKs:

- parsing de `String`, centavos → reais, CEP → `int`, kg → g e horas → dias ficam misturados com a regra de negócio;
- o serviço depende das classes concretas dos fornecedores, então trocar ou atualizar um SDK mexe no checkout;
- testar o "mais barato" exige instanciar os SDKs reais, porque não há uma interface para simular.

## Nova demanda

> "Fechamos com a **TransRápida**. A API dela recebe o CEP de destino **sem hífen** e o peso em **gramas
> (long)**, e responde `RespostaTransRapida(valor como String "18.00", diasUteis)`."

No `antes`, é mais um bloco de conversões dentro do `cotar()`. No `depois`, é um `TransRapidaAdapter`
novo, e o `ServicoDeFrete` não muda.

## Solução esperada

Aplicar **Adapter**: definir a interface que o nosso domínio espera (`Transportadora`) e escrever
um adaptador por SDK, que traduz a chamada e a resposta. Detalhes em [README.md](README.md).
