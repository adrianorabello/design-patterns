# Requirement: propostas de viagem a partir de pacotes-modelo

## Contexto

A agência **ViajaBem** mantém um catálogo de **pacotes-modelo** ("Nordeste Clássico", "Cruzeiro
Caribe"…). O vendedor nunca monta uma viagem do zero: ele **copia um modelo**, coloca o nome do cliente
e personaliza (mais noites, passeios extras). O modelo do catálogo **não pode ser alterado** pela
personalização de uma proposta.

## Requisitos

- Pacote: nome, destino, nº de noites, diária, hospedagem (nome + estrelas), lista de passeios (nome + preço) e cliente.
- **Preço total** = noites × diária + soma dos passeios.
- **Pacote cruzeiro** tem ainda a cabine e uma **taxa portuária fixa de R$ 300,00** somada ao preço.
- `criarProposta(modelo, cliente)` devolve uma cópia **independente** do modelo, com o cliente preenchido.
  Uma proposta de cruzeiro continua sendo um cruzeiro.
- Modelo inexistente → `IllegalArgumentException`.

## Critérios de aceite

- Modelo "Nordeste Clássico": 5 noites × R$ 400 + passeios (Buggy R$ 150, Mergulho R$ 250) = **R$ 2.400,00**.
- Ao adicionar "Jangada R$ 90" na proposta, a proposta vale **R$ 2.490,00** e o modelo continua com **R$ 2.400,00**.
- Modelo "Cruzeiro Caribe": 7 noites × R$ 600 + Snorkel R$ 200 + taxa R$ 300 = **R$ 4.700,00**, cabine "Varanda".

## O problema no código `antes`

`antes/application/CatalogoDePacotes#copiar` faz a cópia **por fora** da classe:

- precisa conhecer **todos os campos** do pacote, e por isso o `PacoteDeViagem` expõe setters só para que alguém consiga copiá-lo;
- usa `instanceof PacoteCruzeiro` para saber qual classe instanciar. Cada tipo novo de pacote é mais um `if`;
- se alguém esquecer o `new ArrayList<>(...)` dos passeios, proposta e modelo passam a **compartilhar a lista**,
  e a personalização de um cliente altera o catálogo (bug clássico de cópia rasa).

## Nova demanda

> "Vamos vender **Intercâmbio**: pacote com escola, curso e valor do curso somado ao preço."

No `antes`, é preciso criar a classe **e** mexer no `copiar()` do catálogo (mais um `instanceof`). No
`depois`, a nova classe `PacoteIntercambio` sabe se clonar sozinha. O catálogo não muda.

## Solução esperada

Aplicar **Prototype**: cada pacote sabe produzir uma cópia de si mesmo (`clonar()`), e o catálogo vira
um **registro de protótipos** que devolve clones. Detalhes em [README.md](README.md).
