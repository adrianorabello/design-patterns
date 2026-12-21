# Requirement: aprovação de reembolso de despesas

## Contexto

Na **LogiPrime**, colaboradores pedem reembolso de despesas de viagem pelo portal de RH. Quem aprova
depende do **valor**, e antes de qualquer alçada existem **validações**. A política muda algumas vezes
por ano (novas checagens, novas alçadas), e cada mudança hoje é um risco.

## Requisitos

A solicitação tem: colaborador, valor (> 0), categoria (`ALIMENTACAO`, `TRANSPORTE`, `HOSPEDAGEM`,
`OUTROS`), se é internacional e se tem comprovante. A avaliação segue **nesta ordem**, e o primeiro que
decide encerra:

| # | Etapa                 | Regra                                   | Decisão                                           |
|---|-----------------------|-----------------------------------------|---------------------------------------------------|
| 1 | Validação             | sem comprovante                         | REJEITADO, "Comprovante obrigatório"              |
| 2 | Aprovação automática  | valor ≤ R$ 100,00                       | APROVADO                                          |
| 3 | Gestor                | valor ≤ R$ 1.000,00                     | APROVADO                                          |
| 4 | Diretor               | valor ≤ R$ 5.000,00                     | APROVADO                                          |
| 5 | CFO                   | valor ≤ R$ 20.000,00                    | APROVADO                                          |
| 6 | Política de reembolso | acima disso                             | REJEITADO, "Valor acima do limite de reembolso"   |

O resultado é `Decisao(status, responsavel, motivo)`. Valor ≤ 0 → `IllegalArgumentException`.

## Critérios de aceite

- R$ 80,00 com comprovante → APROVADO por **Aprovação automática**.
- R$ 1.000,00 → **Gestor**; R$ 1.000,01 → **Diretor**; R$ 15.000,00 → **CFO**.
- R$ 25.000,00 → REJEITADO por **Política de reembolso**.
- Sem comprovante (qualquer valor) → REJEITADO por **Validação**.

## O problema no código `antes`

`antes/application/ServicoDeReembolso#avaliar` é uma escada de `if/else if` com todas as etapas:

- cada mudança na política mexe no mesmo método, que concentra regras de áreas diferentes (RH, financeiro e compliance);
- a **ordem** das etapas está escondida na ordem dos `if`;
- não dá para testar uma etapa isolada, nem montar fluxos diferentes (por exemplo, para outra filial).

## Nova demanda

> "O **Compliance** exige que despesas **internacionais** da categoria **OUTROS** sejam rejeitadas logo
> após a validação do comprovante, com o motivo 'Categoria não permitida em viagens internacionais'."

No `antes`, é mais um `if` encaixado no lugar certo da escada. No `depois`, é uma classe nova
(`VerificacaoDeCompliance`) inserida na montagem da cadeia. Nenhuma etapa existente muda.

## Solução esperada

Aplicar **Chain of Responsibility**: cada etapa vira um *handler* que decide ou repassa a solicitação ao
próximo. A ordem fica explícita na montagem da cadeia. Detalhes em [README.md](README.md).
