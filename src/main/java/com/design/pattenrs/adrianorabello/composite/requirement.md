# Requirement: custo da folha por área do organograma

## Contexto

O RH da **TechNova** precisa responder rápido, para **qualquer nível** do organograma (a empresa
inteira, uma diretoria ou um squad), três perguntas: *quanto custa por mês*, *quantas pessoas tem* e *como é a
estrutura*. Departamentos contêm pessoas e também outros departamentos, em profundidade arbitrária.

## Requisitos

- Funcionário: nome, cargo e salário (≥ 0).
- Departamento: nome e membros (funcionários **e** subdepartamentos).
- **Custo mensal** de um departamento = soma do custo de todos os membros, recursivamente.
- **Quantidade de pessoas** = total de pessoas abaixo dele, recursivamente.
- **Organograma**: uma linha por unidade, com 2 espaços de recuo por nível, no formato
  `Nome (R$ custo)` para departamentos e `Nome - Cargo (R$ salário)` para funcionários.
- Um departamento não pode conter a si mesmo (`IllegalArgumentException`).

## Critérios de aceite

Para a estrutura

```
Diretoria de Tecnologia (R$ 62000.00)
  Ana - CTO (R$ 30000.00)
  Squad Pagamentos (R$ 21000.00)
    Bruno - Dev (R$ 12000.00)
    Carla - QA (R$ 9000.00)
  Squad Mobile (R$ 11000.00)
    Davi - Dev (R$ 11000.00)
```

o custo da diretoria é **R$ 62.000,00**, com **4 pessoas**. O Squad Pagamentos custa **R$ 21.000,00**, com 2 pessoas.

## O problema no código `antes`

`antes/domain/Departamento` guarda **duas listas** (funcionários e subdepartamentos) e
`antes/application/ServicoDeFolha` repete o mesmo "loop duplo + recursão" em `custoMensal`,
`quantidadeDePessoas` e `organograma`:

- o cliente precisa **tratar folha e galho de forma diferente** o tempo todo;
- cada operação nova copia o mesmo esqueleto de recursão;
- um **tipo novo de membro** obriga a criar uma terceira lista e alterar **todos** os métodos do serviço.

## Nova demanda

> "Precisamos incluir os **prestadores PJ** no organograma: nome, empresa e valor mensal do contrato.
> Eles entram no custo e na contagem de pessoas."

No `antes`, isso significa uma terceira lista em `Departamento` e mudanças nos três métodos do serviço.
No `depois`, é uma nova folha (`PrestadorPj`), e nenhuma outra classe muda.

## Solução esperada

Aplicar **Composite**: funcionário e departamento implementam a mesma interface
(`UnidadeOrganizacional`). O departamento guarda uma única lista de unidades e delega a elas, e o cliente
trata **o todo e as partes da mesma forma**. Detalhes em [README.md](README.md).
