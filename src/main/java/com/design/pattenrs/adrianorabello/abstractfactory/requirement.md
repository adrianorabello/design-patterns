# Requirement: faturamento multi-país

## Contexto

A **VendeMais** é uma plataforma de vendas B2B. Ela nasceu no Brasil e abriu operação em Portugal.
Cada venda faturada gera um **documento fiscal**. O imposto, o tipo de documento e o formato da moeda
mudam de país para país e **precisam ser coerentes entre si**. Uma NF-e brasileira com IVA português e
valores em euro é um erro fiscal grave.

## Requisitos

| País     | Documento | Imposto | Alíquota | Moeda (exemplo)    |
|----------|-----------|---------|----------|--------------------|
| Brasil   | `NF-e`    | ICMS    | 18%      | `R$ 1.234,56`      |
| Portugal | `Fatura`  | IVA     | 23%      | `1.234,56 €`       |

- Imposto = valor da venda × alíquota, arredondado para 2 casas (HALF_EVEN).
- Total = valor + imposto.
- Texto do documento: `<Documento> | Cliente: <nome> | Valor: <valor> | <Imposto> (<alíquota>%): <imposto> | Total: <total>`.
- A venda precisa ter cliente e valor maior que zero. Sem isso o faturamento é rejeitado (`IllegalArgumentException`).

## Critérios de aceite

- **Dado** uma venda de R$ 1.000,00 para "Ana" no Brasil, **quando** faturar, **então** o texto é
  `NF-e | Cliente: Ana | Valor: R$ 1.000,00 | ICMS (18%): R$ 180,00 | Total: R$ 1.180,00`.
- **Dado** a mesma venda em Portugal, **então** o texto é
  `Fatura | Cliente: Ana | Valor: 1.000,00 € | IVA (23%): 230,00 € | Total: 1.230,00 €`.

## O problema no código `antes`

`antes/application/ServicoDeFaturamento` tem **três `switch (pais)` independentes**: imposto, tipo de
documento e formato de moeda. Nada garante que as três decisões pertençam ao mesmo país:

- adicionar um país obriga a mexer em todos os `switch` (viola o Open/Closed);
- basta esquecer um `case` para gerar um documento "Frankenstein", com o imposto de um país e a moeda de outro;
- não dá para testar as regras de um país isoladas do resto do serviço.

## Nova demanda

> "Vamos abrir operação no **México** no próximo trimestre: documento `CFDI`, **IVA de 16%** e moeda no
> formato `$1,234.56 MXN`."

No `antes`, isso significa editar o enum e os três `switch` do serviço, que já está em produção. No
`depois`, basta criar uma nova **família** (`FabricaFiscalMexico` e seus produtos), sem tocar no serviço.

## Solução esperada

Usar **Abstract Factory**: uma fábrica por país cria a família completa de objetos fiscais
(calculadora de imposto, formatador de moeda e modelo de documento). O serviço de faturamento conversa
apenas com as interfaces. Detalhes em [README.md](README.md).
