# Requirement: acesso controlado ao prontuário eletrônico

## Contexto

A clínica **VidaPlena** usa um prontuário eletrônico. Carregar o prontuário completo é **caro**, porque
os exames vêm de um sistema de imagens lento. E o acesso é **sensível** (LGPD): cada perfil de usuário
pode ver só uma parte dos dados.

## Requisitos

| Perfil         | Alergias | Exames |
|----------------|----------|--------|
| `MEDICO`       | ✅       | ✅     |
| `ENFERMEIRO`   | ✅       | ❌     |
| `RECEPCIONISTA`| ❌       | ❌     |

- Acesso não permitido → `AcessoNegadoException`, **sem** carregar o prontuário.
- Paciente inexistente → `IllegalArgumentException`.
- O prontuário (com os exames) só deve ser carregado do repositório **quando alguém autorizado precisar dele**.

## Critérios de aceite

Paciente `P1` (Carlos), alergias `Dipirona` e `Penicilina`, exames `Hemograma: Normal` e `Raio-X Tórax: Sem alterações`:

- O médico vê alergias e exames.
- A enfermeira vê as alergias. Ao pedir os exames, recebe `AcessoNegadoException`.
- A recepcionista recebe `AcessoNegadoException` em qualquer consulta, e o repositório **não é acessado**.

## O problema no código `antes`

`antes/application/ServicoDeProntuario`:

- mistura **regra de acesso** com **busca de dados** em cada método (`consultarAlergias` e `consultarExames` repetem `if (perfil == ...)`);
- a cada consulta **recarrega** o prontuário inteiro do repositório (médico que lê alergias e depois exames faz 2 cargas);
- qualquer preocupação transversal nova precisa ser colada em cada método.

## Nova demanda

> "Auditoria LGPD: todo acesso **permitido** a um prontuário deve ser registrado (quem, o quê e de qual paciente)."

No `antes`, é preciso alterar cada método do serviço. No `depois`, é um novo proxy
(`ProntuarioAuditadoProxy`) que envolve o prontuário. A classe real e o proxy de proteção não mudam.

## Solução esperada

Aplicar **Proxy**: o cliente recebe um objeto com a **mesma interface** do prontuário, que controla o
acesso (proxy de proteção) e só cria o prontuário real quando necessário, uma única vez (proxy
virtual). Detalhes em [README.md](README.md).
