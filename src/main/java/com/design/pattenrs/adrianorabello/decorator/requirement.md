# Requirement: preço da corrida com adicionais

## Contexto

O app de mobilidade **VaiLá** calcula o preço da corrida a partir de uma tarifa base e de **adicionais
combináveis**: pedágio, transporte de pet e tarifa dinâmica (horário de pico). Cada adicional aparece
como uma linha no recibo do passageiro. O time de pricing cria adicionais novos com frequência.

## Requisitos

- **Tarifa base** = R$ 5,00 + R$ 1,80/km + R$ 0,35/min. Linha no recibo: `Corrida base: <valor>`.
- **Pedágio**: soma o valor informado (≥ 0). Linha: `Pedágio: <valor>`.
- **Pet**: soma R$ 8,00. Linha: `Pet: 8.00`.
- **Tarifa dinâmica**: multiplica **tudo o que veio antes** por um fator entre 1,0 e 3,0. Linha: `Dinâmica x<fator>`.
- Ordem de aplicação: base → pedágio → pet → dinâmica.
- Distância ou duração ≤ 0, pedágio negativo e fator fora de 1,0..3,0 → `IllegalArgumentException`.

## Critérios de aceite

Corrida de 10 km e 20 min:

| Adicionais                      | Valor      |
|---------------------------------|------------|
| nenhum                          | R$ 30,00   |
| pedágio 6,40 + pet              | R$ 44,40   |
| pedágio 6,40 + pet + dinâmica 1,5 | R$ 66,60 |

Recibo do último caso: `Corrida base: 30.00`, `Pedágio: 6.40`, `Pet: 8.00`, `Dinâmica x1.5`.

## O problema no código `antes`

`antes/application/CalculadoraDeCorrida#calcular(corrida, pet, pedagio, dinamica)`:

- recebe um parâmetro (`boolean` ou valor `nullable`) **por adicional**, e a assinatura cresce a cada novo adicional;
- é um bloco de `if` em sequência: o método inteiro precisa ser lido para entender um adicional;
- todo adicional novo mexe na mesma classe e em **todas** as chamadas (viola o Open/Closed);
- não é possível testar um adicional sozinho.

## Nova demanda

> "A partir do mês que vem, corridas **noturnas** (22h às 6h) têm acréscimo de **20%** sobre o valor acumulado."

No `antes`, é mais um parâmetro e mais um `if` dentro de `calcular`. No `depois`, é uma classe
nova, `AdicionalNoturno`, que "embrulha" a tarifa.

## Solução esperada

Aplicar **Decorator**: cada adicional é um objeto que implementa a mesma interface da tarifa e
**envolve** outra tarifa, somando o seu comportamento. As combinações são montadas empilhando
decoradores. Detalhes em [README.md](README.md).
