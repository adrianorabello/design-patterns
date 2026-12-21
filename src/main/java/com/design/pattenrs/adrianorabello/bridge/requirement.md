# Requirement: relatórios gerenciais em vários formatos

## Contexto

A rede de papelarias **PapelCia** gera relatórios diários para gerentes de loja. Existem **tipos** de
relatório (vendas, estoque…) e **formatos** de saída (CSV para planilha, Markdown para o wiki interno…).
Os dois eixos crescem de forma independente: o financeiro pede tipos novos e a TI pede formatos novos.

## Requisitos

**Tipos de relatório**

- **Vendas**: colunas `Produto`, `Quantidade`, `Total` (quantidade × valor unitário, 2 casas). Rodapé: `Total geral: <soma>`.
- **Estoque**: colunas `Produto`, `Quantidade`, `Situação` (`REPOR` se quantidade < mínimo, senão `OK`).
  Rodapé: `Itens para repor: <n>`.

**Formatos**

| Elemento  | CSV                       | Markdown                                   |
|-----------|---------------------------|--------------------------------------------|
| Título    | `# <título>`              | `## <título>`                              |
| Cabeçalho | `A;B;C`                   | `\| A \| B \| C \|` + linha `\|---\|---\|---\|` |
| Linha     | `x;y;z`                   | `\| x \| y \| z \|`                        |
| Rodapé    | `# <texto>`               | `**<texto>**`                              |

Os elementos são unidos por quebra de linha (`\n`). Relatório sem nenhuma linha de dados → `IllegalArgumentException`.

## Critérios de aceite

Vendas `Caneta 10 × 2,50` e `Caderno 5 × 10,00` em CSV:

```
# Relatório de Vendas
Produto;Quantidade;Total
Caneta;10;25.00
Caderno;5;50.00
# Total geral: 75.00
```

## O problema no código `antes`

O `antes` usa herança nos **dois eixos ao mesmo tempo**: `RelatorioDeVendas` → `RelatorioDeVendasCsv`,
`RelatorioDeVendasMarkdown`, e `RelatorioDeEstoque` → `RelatorioDeEstoqueCsv`, `RelatorioDeEstoqueMarkdown`.

- São **tipos × formatos** classes (hoje 2 × 2 = 4). Um formato novo cria uma classe **por tipo**.
- A lógica de formatação CSV está **duplicada** em `RelatorioDeVendasCsv` e `RelatorioDeEstoqueCsv` (o mesmo vale para Markdown).
- O formato é decidido na compilação: não dá para gerar o **mesmo** relatório em outro formato em tempo de execução.

## Nova demanda

> "O portal do gerente vai exibir os relatórios em **HTML**."

No `antes`, isso exige `RelatorioDeVendasHtml` **e** `RelatorioDeEstoqueHtml` (e mais um para cada tipo
futuro). No `depois`, basta uma classe: `FormatoHtml`.

## Solução esperada

Aplicar **Bridge**: separar a abstração (**o que** o relatório contém) da implementação (**como** ele é
escrito) em duas hierarquias ligadas por composição. Detalhes em [README.md](README.md).
