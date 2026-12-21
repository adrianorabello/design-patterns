# Requirement: mapa de assentos para venda de ingressos

## Contexto

A **IngressoJá** vende ingressos para estádios. O app mostra o **mapa de assentos** inteiro, e cada
assento exibe a cor do setor, o preço e, ao tocar, a **imagem da visão do campo** daquele setor
(~4 KB cada, vinda do armazenamento de imagens). Um estádio médio tem **40 mil assentos**, mas só **3 ou 4 setores**.

## Requisitos

- Montar o mapa por fileiras: `adicionarFileira(setor, preço, cor, fila, quantidade)` cria os assentos `1..quantidade`.
- Cada assento tem dados **próprios** (fila, número, ocupado) e dados **do setor** (nome, preço, cor, imagem da visão).
- `reservar(fila, número)` marca o assento como ocupado e devolve o preço.
  - Assento já ocupado → `IllegalStateException`.
  - Assento inexistente → `IllegalArgumentException`.
- `desenhar(fila)` devolve uma linha por assento: `[<cor>] <fila>-<número> livre|ocupado`.
- Expor quantas imagens foram carregadas do armazenamento e quantos bytes de imagem estão em memória.

## Critérios de aceite

Mapa com fileiras A e B (Arquibancada Norte, R$ 80,00, azul, 500 assentos cada) e C (Cadeira Superior, R$ 150,00, verde, 300 assentos):

- `reservar("C", 12)` → **R$ 150,00**. Reservar de novo → `IllegalStateException`.
- `desenhar("C")` começa com `[verde] C-1 livre`. Depois da reserva, contém `[verde] C-12 ocupado`.
- O mapa tem **1.300 assentos**.

## O problema no código `antes`

`antes/domain/Assento` guarda **tudo**, inclusive o `byte[] imagemDaVisao`. `antes/domain/MapaDoEstadio`
carrega a imagem **uma vez por assento**:

- 1.300 assentos geram **1.300 leituras** no armazenamento e ~5,3 MB de imagens **idênticas** em memória;
- com 40 mil assentos são ~160 MB, e o app mobile trava;
- nome, preço e cor do setor também se repetem milhares de vezes.

## Nova demanda

> "O estádio vai sediar a final do campeonato com **80 mil assentos** e um setor novo, o **Camarote**
> (R$ 450,00, dourado). O mapa precisa abrir no celular."

No `antes`, seriam 80 mil leituras de imagem e ~320 MB. No `depois`, o mapa de 80 mil assentos faz só
**uma leitura por setor** (4 no total).

## Solução esperada

Aplicar **Flyweight**: separar o estado **intrínseco** (dados do setor, compartilháveis e imutáveis) do
estado **extrínseco** (fila, número, ocupado). Uma fábrica garante **uma única instância por setor**,
compartilhada por todos os assentos. Detalhes em [README.md](README.md).
