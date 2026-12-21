# Requirement: regras de cupom configuráveis pelo marketing

## Contexto

O time de marketing da loja **CompraCerta** cria cupons toda semana e não quer depender de deploy para
cada regra. Por isso, as regras de elegibilidade são escritas numa **mini-linguagem** e salvas no
cadastro do cupom, por exemplo: `total >= 100 E categoria = ELETRONICOS`.

## Requisitos

**Variáveis do carrinho**

| Campo       | Tipo   | Operadores aceitos         |
|-------------|--------|----------------------------|
| `total`     | número | `>=` `<=` `>` `<` `=`      |
| `itens`     | número | `>=` `<=` `>` `<` `=`      |
| `categoria` | texto  | `=`                        |
| `cliente`   | texto  | `=`                        |

**Gramática** (tokens separados por espaço; `E` tem precedência sobre `OU`):

```
regra      := termo ( "OU" termo )*
termo      := comparacao ( "E" comparacao )*
comparacao := CAMPO OPERADOR VALOR
```

- Regra vazia, incompleta, com campo desconhecido ou operador não aceito para o campo → `IllegalArgumentException`.

## Critérios de aceite

| Regra                                       | Carrinho                                   | Aplica? |
|---------------------------------------------|--------------------------------------------|---------|
| `total >= 200`                              | total 250                                  | sim     |
| `total >= 200`                              | total 150                                  | não     |
| `total >= 100 E categoria = ELETRONICOS`    | total 120, ELETRONICOS                     | sim     |
| `total >= 100 E categoria = ELETRONICOS`    | total 120, LIVROS                          | não     |
| `cliente = VIP OU total > 500 E itens >= 3` | cliente VIP, total 50                      | sim     |
| `cliente = VIP OU total > 500 E itens >= 3` | cliente NORMAL, total 600, 3 itens         | sim     |
| `cliente = VIP OU total > 500 E itens >= 3` | cliente NORMAL, total 600, 2 itens         | não     |

## O problema no código `antes`

`antes/application/ValidadorDeCupom#aplica` **interpreta texto com `split`** e `switch` num único método:

- a precedência `E`/`OU` depende da **ordem dos `split`**, e qualquer operador novo bagunça tudo;
- a regra é re-analisada **a cada carrinho** avaliado;
- análise (sintaxe) e avaliação (semântica) estão misturadas, e não há uma estrutura que possa ser testada, impressa ou reaproveitada.

## Nova demanda

> "Precisamos negar condições: `total >= 100 E NAO categoria = LIVROS`."

No `antes`, o `NAO` precisa ser tratado no meio dos `split` e do `switch`, o que é frágil. No `depois`,
entra a classe `ExpressaoNao` e uma regra a mais na gramática do analisador.

## Solução esperada

Aplicar **Interpreter**: cada regra da gramática vira uma classe (`Comparacao`, `ExpressaoE`,
`ExpressaoOu`). A regra em texto é convertida **uma vez** em uma árvore de expressões, que depois é
interpretada contra cada carrinho. Detalhes em [README.md](README.md).
