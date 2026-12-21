# Requirement: coordenação de pousos e decolagens

## Contexto

O **Aeroporto Regional Serra Azul** está informatizando o controle de pista. Cada aeronave no sistema
pode pedir para **pousar** ou **decolar**, mas só existe **uma pista**: duas aeronaves nunca podem usá-la
ao mesmo tempo. Quando a pista é liberada, a próxima da fila precisa ser chamada automaticamente.

## Requisitos

Estados da aeronave: `EM_VOO`, `AGUARDANDO_POUSO`, `POUSANDO`, `EM_SOLO`, `AGUARDANDO_DECOLAGEM`, `DECOLANDO`, `PARTIU`.

- `solicitarPouso()` (só `EM_VOO`): pista livre → `POUSANDO`; ocupada → `AGUARDANDO_POUSO`.
- `solicitarDecolagem()` (só `EM_SOLO`): pista livre → `DECOLANDO`; ocupada → `AGUARDANDO_DECOLAGEM`.
- `liberarPista()` (só `POUSANDO`/`DECOLANDO`): quem pousou vai para `EM_SOLO` e quem decolou vai para `PARTIU`.
  Em seguida, a próxima da fila é autorizada:
  - **pousos têm prioridade** sobre decolagens (combustível);
  - dentro de cada tipo, vale a **ordem de chegada**.
- Toda comunicação fica registrada: `<prefixo> autorizada a pousar|decolar` e `<prefixo> aguardando para pousar|decolar`.
- Operação fora do estado permitido → `IllegalStateException`.

## Critérios de aceite

1. A pede pouso → `POUSANDO`. B pede pouso → aguarda. C (em solo) pede decolagem → aguarda. D pede pouso → aguarda.
2. A libera → A `EM_SOLO` e **B** autorizada a pousar (pouso antes de decolagem; B chegou antes de D).
3. B libera → **D** autorizada a pousar (mesmo com C esperando há mais tempo).
4. D libera → **C** autorizada a decolar. C libera → C `PARTIU`.

## O problema no código `antes`

Em `antes/domain/Aeronave`, **cada aeronave conhece todas as outras** (lista de tráfego compartilhada):

- para saber se a pista está livre, ela varre a lista procurando quem está `POUSANDO`/`DECOLANDO`;
- ao liberar a pista, ela **escolhe a próxima e altera o estado de outra aeronave** diretamente;
- a regra de prioridade e a fila (senhas) estão **dentro da aeronave**, que deveria só saber voar.
  São N aeronaves conversando com N−1 outras, numa malha de dependências.

## Nova demanda

> "O aeroporto inaugurou a **segunda pista**. Agora duas aeronaves podem usar pistas ao mesmo tempo."

No `antes`, a regra de "pista livre" e a escolha da próxima estão espalhadas dentro da `Aeronave`, e
é preciso reescrevê-las ali. No `depois`, basta usar outro mediador (`TorreDeVariasPistas`). A classe
`Aeronave` não muda.

## Solução esperada

Aplicar **Mediator**: as aeronaves falam **só com a torre de controle**, que concentra a regra de
coordenação (fila, prioridade, pista). Detalhes em [README.md](README.md).
