# Requirement: modos de reprodução da playlist

## Contexto

O app de streaming **SomLivre** permite tocar uma playlist de vários jeitos: **em ordem**, **aleatório**
e **só as não ouvidas**. O player, o exportador e a tela de "próximas músicas" percorrem a playlist,
cada um do seu jeito. O time de recomendação quer lançar modos novos todo trimestre.

## Requisitos

- Música: título (obrigatório), artista, duração em segundos e se já foi ouvida.
- A playlist aceita no **máximo 100 músicas**. A 101ª → `IllegalStateException`. Título vazio → `IllegalArgumentException`.
- Modos de reprodução (o player devolve a lista de títulos na ordem em que tocariam):
  - **Sequencial**: ordem de inclusão.
  - **Aleatório**: embaralhado de forma **reproduzível** a partir de uma semente (mesma semente, mesma ordem).
  - **Só não ouvidas**: ordem de inclusão, pulando as já ouvidas.

## Critérios de aceite

Playlist: `Garota de Ipanema` (Tom, ouvida), `Águas de Março` (Tom), `Construção` (Chico), `Asa Branca` (Gonzaga, ouvida), `Cálice` (Chico).

- Sequencial → as 5, na ordem.
- Só não ouvidas → `Águas de Março`, `Construção`, `Cálice`.
- Aleatório com semente 42 → as mesmas 5 músicas, sempre na mesma ordem para a mesma semente.

## O problema no código `antes`

`antes/domain/Playlist` **expõe o array interno** (`getMusicas()` + `getQuantidade()`) e
`antes/application/Player` percorre esse array com índice em cada modo:

- o player conhece a estrutura interna (array com posições vazias no fim), e trocar para lista ou banco quebra todos os clientes;
- a lógica de "como percorrer" (pular ouvidas, embaralhar) fica **no cliente** e é duplicada em quem precisar dela;
- não há como dois percursos acontecerem ao mesmo tempo de forma independente.

## Nova demanda

> "Novo modo **Rádio**: intercalar artistas, nunca tocando duas músicas seguidas do mesmo artista
> enquanto houver outro disponível (rodízio na ordem em que os artistas aparecem)."

Resultado esperado: `Garota de Ipanema`, `Construção`, `Asa Branca`, `Águas de Março`, `Cálice`.

No `antes`, é mais um método com laços aninhados no `Player`, que mexe direto no array. No `depois`, é um
novo iterador (`IteradorIntercalandoArtistas`) exposto pela playlist, e o player não muda.

## Solução esperada

Aplicar **Iterator**: a playlist esconde como guarda as músicas e oferece **iteradores**, um por modo
de percurso. Os clientes só usam `hasNext()`/`next()` (ou `for-each`). Detalhes em [README.md](README.md).
