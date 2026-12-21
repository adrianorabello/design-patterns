# Requirement: versões salvas no configurador de carro

## Contexto

A montadora **Auttora** tem um configurador on-line em que o cliente monta o carro (cor, motor e
opcionais) e vê o preço na hora. Os clientes pedem para **salvar versões** ("Econômico", "Top") e
**voltar** a qualquer uma delas para comparar, sem precisar refazer tudo.

## Requisitos

Preço = **R$ 90.000,00** + adicionais:

| Item         | Opções e acréscimos                                                           |
|--------------|-------------------------------------------------------------------------------|
| Cor          | `BRANCO`, `VERMELHO` (sólidas, +0); `PRATA`, `PRETO` (metálicas, +R$ 2.500)   |
| Motor        | `MOTOR_1_0` (+0), `MOTOR_1_6` (+R$ 8.000), `MOTOR_2_0_TURBO` (+R$ 18.000)     |
| Opcionais    | `MULTIMIDIA` (+R$ 3.500), `TETO_SOLAR` (+R$ 6.000), `BANCOS_DE_COURO` (+R$ 4.000) |

- Configuração inicial: `BRANCO`, `MOTOR_1_0`, sem opcionais.
- **Regra de engenharia:** teto solar exige motor 1.6 ou superior (`IllegalStateException`), nos dois sentidos:
  não dá para adicionar o teto com motor 1.0, nem trocar para 1.0 com teto.
- `salvar(nome)` guarda a configuração atual. `restaurar(nome)` volta exatamente para ela.
  Versão inexistente → `IllegalArgumentException`.
- Alterar a configuração depois de salvar **não** pode alterar a versão salva.

## Critérios de aceite

1. PRATA + MOTOR_1_6 + MULTIMIDIA → **R$ 104.000,00**. Salvar como "Econômico".
2. PRETO + MOTOR_2_0_TURBO + TETO_SOLAR + BANCOS_DE_COURO → **R$ 124.000,00**. Salvar como "Top".
3. Restaurar "Econômico" → R$ 104.000,00, PRATA, MOTOR_1_6, [MULTIMIDIA].

## O problema no código `antes`

Para conseguir salvar e restaurar, `antes/domain/ConfiguracaoDoCarro` **expõe setters públicos** de todo o
estado, e `antes/application/HistoricoDeVersoes` copia campo a campo para uma `CopiaDaConfiguracao`:

- o **encapsulamento quebra**, porque qualquer código pode chamar `setMotor(MOTOR_1_0)` e furar a regra do teto solar;
- o histórico precisa **conhecer cada campo**: um campo novo exige mexer em 3 classes;
- esquecer de copiar a lista de opcionais faz a versão salva **mudar junto** com a configuração atual.

## Nova demanda

> "Agora o cliente escolhe as **rodas**: `ARO_16` (+0) ou `ARO_18` (+R$ 3.000). As versões salvas precisam
> guardar as rodas também."

No `antes`, é preciso alterar a configuração, a cópia e o histórico. No `depois`, só a
`ConfiguracaoDoCarro` (dona do estado e do seu memento) muda. O `HistoricoDeVersoes` não é tocado.

## Solução esperada

Aplicar **Memento**: a própria configuração gera um **snapshot opaco** do seu estado e sabe se restaurar
a partir dele. O histórico só guarda esses snapshots, sem conseguir lê-los. Detalhes em [README.md](README.md).
