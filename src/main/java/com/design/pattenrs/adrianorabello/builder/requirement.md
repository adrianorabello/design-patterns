# Requirement: cotação de apólice de seguro auto

## Contexto

A **SeguraJá** é uma corretora digital de seguro auto. O corretor monta a apólice no app escolhendo
coberturas opcionais e o sistema calcula o **prêmio anual** na hora. Hoje existem ~10 atributos por
apólice, quase todos opcionais, e o time de produto inventa uma cobertura nova a cada trimestre.

## Requisitos

Obrigatórios: **segurado**, **placa** e **valor do veículo** (> 0).

| Item                          | Como entra no prêmio            |
|-------------------------------|---------------------------------|
| Base (sempre)                 | 2% do valor do veículo          |
| Colisão (opcional)            | + 1,5% do valor do veículo      |
| Roubo/furto (opcional)        | + 1% do valor do veículo        |
| Danos a terceiros (opcional)  | + 0,5% do limite contratado     |
| Carro reserva (0 a 30 dias)   | + R$ 15,00 por dia              |
| Assistência 24h (opcional)    | + R$ 120,00                     |
| Classe de bônus (0 a 10)      | − 3% do subtotal por classe     |

- Prêmio arredondado para 2 casas (HALF_EVEN).
- **Carro reserva só pode ser contratado junto com colisão ou roubo.**
- Classe de bônus fora de 0..10, dias de carro reserva fora de 0..30 ou obrigatórios ausentes → `IllegalArgumentException`.

Pacotes prontos oferecidos pelo app:

- **Básico**: terceiros R$ 50.000 + assistência 24h.
- **Completo**: colisão + roubo + terceiros R$ 100.000 + 7 dias de carro reserva + assistência 24h.

## Critérios de aceite

- Veículo de R$ 80.000 só com os obrigatórios → prêmio **R$ 1.600,00**.
- Veículo de R$ 80.000 no pacote Básico → **R$ 1.970,00**.
- Veículo de R$ 80.000 no pacote Completo → **R$ 4.325,00**; com classe de bônus 3 → **R$ 3.935,75**.

## O problema no código `antes`

`antes/domain/Apolice` usa **construtores telescópicos** (4 construtores encadeados, o maior com 9
parâmetros). Em `antes/application/ServicoDeCotacao` as chamadas viram
`new Apolice("Ana", "ABC1D23", valor, true, true, null, 7, true, 0)`:

- ninguém sabe o que é cada `true`, e trocar a ordem de dois `boolean` compila e gera apólice errada;
- para usar só "assistência 24h" é preciso passar todos os parâmetros anteriores com `false`/`null`;
- cada cobertura nova cria mais um construtor **e** quebra todas as chamadas existentes.

## Nova demanda

> "Precisamos lançar a cobertura de **vidros** (+ R$ 250,00 fixos no prêmio)."

No `antes`, isso pede um 10º parâmetro e a revisão de todas as chamadas. No `depois`, é um método
`comVidros()` no Builder. Ninguém que já usa o Builder precisa mudar.

## Solução esperada

Aplicar **Builder**: a apólice é montada passo a passo por um objeto construtor fluente, que valida
tudo no `build()`. Os pacotes prontos ficam num **Director**. Detalhes em [README.md](README.md).
