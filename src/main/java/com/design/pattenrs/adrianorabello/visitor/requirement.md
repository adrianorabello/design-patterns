# Requirement: relatórios da carteira de investimentos

## Contexto

A corretora **InvesteMais** mostra ao cliente um painel com a carteira de investimentos. A carteira
tem **tipos de ativo estáveis** (ações, CDBs e fundos imobiliários), mas o time de produto cria
**novas análises** sobre eles o tempo todo: valor de mercado, rendimento estimado, extrato, risco…

## Requisitos

| Ativo                    | Dados                                                    | Valor de mercado        | Rendimento anual estimado          | Linha do extrato |
|--------------------------|----------------------------------------------------------|-------------------------|------------------------------------|------------------|
| **Ação**                 | ticker, quantidade, preço atual, dividend yield anual    | quantidade × preço      | valor de mercado × dividend yield  | `Ação PETR4: 100 x R$ 38.50 = R$ 3850.00` |
| **CDB**                  | banco, valor aplicado, taxa anual                        | valor aplicado          | valor aplicado × taxa              | `CDB Banco Azul: aplicado R$ 10000.00 a 12% a.a.` |
| **Fundo imobiliário**    | ticker, cotas, preço da cota, rendimento mensal por cota | cotas × preço da cota   | cotas × rendimento mensal × 12     | `FII HGLG11: 50 cotas x R$ 160.00 = R$ 8000.00` |

- Todos os valores com 2 casas (HALF_EVEN).
- A carteira expõe: `valorTotal()`, `rendimentoAnualEstimado()` e `extrato()` (uma linha por ativo, na ordem de inclusão).
- Quantidade/cotas ≤ 0 ou valores negativos → `IllegalArgumentException`.

## Critérios de aceite

Carteira com PETR4 (100 × R$ 38,50, DY 8%), CDB Banco Azul (R$ 10.000,00 a 12%) e HGLG11 (50 × R$ 160,00, R$ 1,10/cota/mês):

- Valor total: **R$ 21.850,00**.
- Rendimento anual estimado: 308,00 + 1.200,00 + 660,00 = **R$ 2.168,00**.

## O problema no código `antes`

`antes/domain/Carteira` implementa cada análise com uma **cadeia de `instanceof`** sobre os ativos
(`valorTotal`, `rendimentoAnualEstimado`, `extrato`):

- cada análise nova repete a mesma cadeia de `if (ativo instanceof ...)`;
- a lógica de uma análise fica misturada com as outras dentro da `Carteira`;
- se alguém esquece um tipo numa cadeia, o erro só aparece **em tempo de execução** (o `else` final lança exceção).

## Nova demanda

> "Compliance pediu a **exposição por risco**: ação = ALTO, fundo imobiliário = MÉDIO, CDB = BAIXO, com
> o valor de mercado somado por nível."

Resultado esperado: ALTO R$ 3.850,00; MÉDIO R$ 8.000,00; BAIXO R$ 10.000,00.

No `antes`, é mais uma cadeia de `instanceof` na `Carteira`. No `depois`, é um novo visitante
(`ClassificacaoDeRisco`). Nenhuma classe de ativo é alterada.

## Solução esperada

Aplicar **Visitor**: cada análise vira um objeto visitante com um método por tipo de ativo, e cada
ativo só sabe "aceitar" um visitante (*double dispatch*). Detalhes em [README.md](README.md).
