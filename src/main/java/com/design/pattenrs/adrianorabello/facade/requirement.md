# Requirement: abertura de conta digital

## Contexto

O banco digital **Nubra** abre contas pelo **app** e pelo **internet banking**. Abrir uma conta envolve
quatro sistemas que não se conhecem: bureau de crédito, core bancário, emissor de cartões e serviço de
e-mail. Cada canal foi escrito por um squad diferente, e os dois orquestram esses sistemas por conta
própria.

## Requisitos

1. Validar a solicitação: nome, CPF com 11 dígitos e e-mail.
2. Consultar o **score** no bureau. Se o score for **< 400**, recusar (`AberturaRecusadaException`) **sem** criar conta, cartão ou e-mail.
3. Criar a conta no core bancário (número `0001-<sequencial>`).
4. Emitir o cartão com limite definido pelo score:

   | Score     | Limite      |
   |-----------|-------------|
   | ≥ 800     | R$ 5.000,00 |
   | 600 a 799 | R$ 2.000,00 |
   | 400 a 599 | R$ 500,00   |

5. Enviar o e-mail de boas-vindas: `Olá <nome>, sua conta <número> está pronta!`.
6. Devolver `ContaAberta(numeroDaConta, finalDoCartao, limiteDoCartao)`.

## Critérios de aceite

- Score 850 → conta `0001-1`, cartão com final `0001`, limite R$ 5.000,00 e um e-mail enviado.
- Score 350 → `AberturaRecusadaException`, nenhuma conta criada e nenhum e-mail enviado.
- O resultado é **o mesmo** pelo app e pelo internet banking.

## O problema no código `antes`

`antes/canal/AppMobile#abrirConta` e `antes/canal/InternetBanking#abrirConta` têm **a mesma
orquestração copiada**:

- cada canal conhece e depende diretamente de **4 subsistemas** e da ordem certa de chamá-los;
- a regra de limite por score está **duplicada**, e uma mudança em um canal pode não chegar ao outro;
- abrir um terceiro canal (agência, parceiros) significa copiar tudo de novo.

## Nova demanda

> "Toda conta nova deve ter a **chave PIX (CPF)** registrada automaticamente no diretório do Banco Central."

No `antes`, essa mudança precisa ser feita em **cada canal**. No `depois`, entra um subsistema novo
(`DiretorioPix`) e uma linha **só na fachada**. Os canais não mudam.

## Solução esperada

Aplicar **Facade**: criar `AberturaDeContaFacade`, um ponto de entrada único e simples para o processo,
que esconde os subsistemas e a ordem das chamadas. Os canais passam a depender só dela. Detalhes em
[README.md](README.md).
