# Requirement: onboarding de entregadores

## Contexto

O app de delivery **RapiDog** cadastra novos entregadores toda semana. O processo de **onboarding** tem
sempre as mesmas etapas, **na mesma ordem**, mas alguns detalhes mudam conforme o veículo (carro ou
moto). Uma etapa fora de ordem, como ativar alguém antes da checagem de antecedentes, é um risco jurídico.

## Requisitos

Etapas, nesta ordem (a primeira reprovação **interrompe** o processo):

| # | Etapa                    | Carro                         | Moto                          |
|---|--------------------------|-------------------------------|-------------------------------|
| 1 | Validar documentos       | CNH com categoria **B**       | CNH com categoria **A**       |
| 2 | Checar antecedentes      | comum: precisam estar limpos  | comum                         |
| 3 | Vistoriar veículo        | ano ≥ **2012**                | ano ≥ **2015**                |
| 4 | Definir área de atuação  | raio de **30 km**             | raio de **15 km**             |
| 5 | Ativar cadastro          | comum                         | comum                         |

- Cada etapa concluída é registrada: `Documentos validados`, `Antecedentes verificados`,
  `Veículo vistoriado`, `Área definida: <n> km`, `Cadastro ativado`.
- Motivos de reprovação: `CNH categoria B obrigatória`, `CNH categoria A obrigatória`,
  `Antecedentes criminais pendentes`, `Veículo anterior a <ano>`.
- Candidato sem nome → `IllegalArgumentException`.

## Critérios de aceite

- Carro, CNH B, 2018, antecedentes limpos → **aprovado**, 5 etapas, raio de 30 km.
- Moto com antecedentes pendentes → **reprovado** ("Antecedentes criminais pendentes"), etapas: só `Documentos validados`.
- Carro 2010 → **reprovado** ("Veículo anterior a 2012") depois de validar documentos e antecedentes.

## O problema no código `antes`

`antes/onboarding/OnboardingDeCarro` e `antes/onboarding/OnboardingDeMoto` têm **cada um o algoritmo
inteiro** (`executar`):

- as etapas comuns (antecedentes, registro, ativação) estão **copiadas** nas duas classes;
- nada garante a **ordem** das etapas: um ajuste num fluxo pode não ser feito no outro;
- um terceiro tipo de veículo significa copiar o método inteiro mais uma vez.

## Nova demanda

> "Vamos aceitar entregadores de **bicicleta**: não exigem CNH, **não têm vistoria** e atuam num raio de **5 km**."

No `antes`, é mais uma cópia completa do processo. No `depois`, é uma subclasse pequena
(`OnboardingDeBicicleta`) que só preenche os passos que variam e "desliga" a vistoria por um *hook*.

## Solução esperada

Aplicar **Template Method**: o esqueleto do processo fica num método `final` da superclasse, e as
subclasses implementam só os passos que variam. Detalhes em [README.md](README.md).
