# Design Patterns — Exemplos em Java e Spring Boot

Repositório de apoio aos vídeos sobre Design Patterns. Cada padrão vive em uma branch
própria (`strategy`, `factory`, …) com o código executável e os testes.

O roteiro narrado do vídeo do Factory está em [`README-FACTORY.md`](README-FACTORY.md).
Este documento aqui é a parte técnica: **o que o código faz e por que ele está escrito assim**.

- **Java:** 21
- **Spring Boot:** 4.1.0
- **Testes:** JUnit 5 + Mockito

> ### ⚠️ Este branch está no estado *antes* da refatoração, de propósito
>
> O pacote `factory` guarda hoje o **ponto de partida do vídeo**: sem interface, sem
> factory, com o `switch` dando `new` dentro do service. É desse código que a gravação
> parte.
>
> A **versão refatorada completa** — interface, factory com registro automático e os
> 9 testes — está preservada no commit `c068c9f`:
>
> ```bash
> git show c068c9f --stat          # o que mudou
> git checkout c068c9f -- src/     # trazer o "depois" de volta
> ```
>
> Todo o resto deste documento descreve **o destino** da refatoração, não o código atual.

---

## Estrutura — pacote `factory`

Estado atual (o "antes"):

```text
factory/
├── TipoNotificacao.java      enum: EMAIL, SMS (+ PUSH comentado)
├── NotificadorEmail.java     sem interface, método enviarNotificacaoEmail
├── NotificadorSMS.java       sem interface, método enviarNotificacaoSMS
├── NotificadorService.java   o switch com "new" dentro
└── DemoAntes.java            main() para rodar a demonstração ao vivo
```

Estado ao final da refatoração (commit `c068c9f`):

```text
factory/
├── TipoNotificacao.java      enum: EMAIL, SMS
├── Notificador.java          interface (abstração)
├── NotificadorEmail.java     implementação
├── NotificadorSMS.java       implementação
├── NotificadorFactory.java   centraliza a decisão de qual implementação usar
└── NotificadorService.java   orquestra: pede o notificador e delega
```

Fluxo de uma chamada:

```text
NotificadorService.notificar(EMAIL, "Ola mundo")
        ↓
NotificadorFactory.criarNotificador(EMAIL)
        ↓  valida o tipo e devolve a abstração
Notificador.notificar("Ola mundo")
        ↓
NotificadorEmail  (o service nunca soube que era essa classe)
```

---

## Rodando o "antes" na gravação

```bash
./mvnw compile exec:java -Dexec.mainClass=com.design.pattenrs.adrianorabello.factory.DemoAntes
```

```text
Enviando notificação por email: Seu pedido foi aprovado
Enviando notificação por SMS: Seu pedido foi aprovado
```

**O momento da falha silenciosa:** descomente `, PUSH` no `TipoNotificacao`, descomente a
última linha do `DemoAntes` e rode de novo. O código compila, executa, não imprime a
terceira linha e não lança exceção nenhuma. A mensagem sumiu — e o compilador não avisou,
porque `switch` em statement não exige exaustividade.

`NotificadorServiceTest` passa nesse estado, e é esse o incômodo: para testar o service é
preciso `Mockito.mockConstruction` interceptando o operador `new`. Precisar desse recurso
já é o sintoma do acoplamento.

---

## Refatoração aplicada

O ponto de partida era um `NotificadorService` que decidia e enviava ao mesmo tempo,
instanciando classes concretas dentro de um `switch`:

```java
// ANTES
public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {

    Objects.requireNonNull(tipoNotificacao, "Tipo de notificação não pode ser nulo");

    switch (tipoNotificacao) {
        case EMAIL:
            new NotificadorEmail().notificarEmail(mensagem);
            break;
        case SMS:
            new NotificadorSMS().notificarSMS(mensagem);
            break;
    }
}
```

Abaixo, cada mudança e o motivo dela.

### 1. Interface `Notificador` restaurada

Sem a interface não existe Factory — existe um `switch` que dá `new` em classes concretas
com **nomes de método diferentes** (`notificarEmail`, `notificarSMS`). Não há nada em comum
entre elas que o service possa manipular de forma genérica.

```java
public interface Notificador {

    TipoNotificacao tipo();

    void notificar(String mensagem);
}
```

O método `tipo()` faz cada implementação declarar a que canal ela responde. É ele que
permite o registro automático da factory (item 3) — cada notificador diz quem é, em vez
de a factory ter que saber.

### 2. Método unificado nas implementações

`notificarEmail` e `notificarSMS` viraram `notificar`, com `@Override`. É o que torna as
implementações **intercambiáveis** — quem chama pede "algo que sabe notificar" e não
precisa saber qual chegou.

### 3. `NotificadorFactory` — as implementações se registram sozinhas

A versão intermediária deste exemplo usava um `switch` exaustivo sobre o enum. Funciona,
mas tem um custo: **cada canal novo obriga a editar a factory**. O Open/Closed fica pela
metade — a mudança está concentrada num lugar previsível, e não espalhada, mas ainda é
uma edição em arquivo existente.

A versão final entrega essa montagem ao Spring:

```java
@Component
public class NotificadorFactory {

    private final Map<TipoNotificacao, Notificador> notificadores;

    public NotificadorFactory(List<Notificador> notificadores) {
        this.notificadores = notificadores.stream()
                .collect(Collectors.toMap(Notificador::tipo, Function.identity()));
    }

    public Notificador criarNotificador(TipoNotificacao tipoNotificacao) {

        Objects.requireNonNull(tipoNotificacao, "Tipo de notificação não pode ser nulo");

        Notificador notificador = notificadores.get(tipoNotificacao);
        if (notificador == null) {
            throw new IllegalArgumentException("Nenhum notificador para o tipo " + tipoNotificacao);
        }
        return notificador;
    }
}
```

O Spring injeta **todos** os beans que implementam `Notificador` como uma `List`, e o
construtor indexa essa lista pelo `tipo()` de cada um. Um canal novo é uma classe nova
anotada com `@Component` — nenhum arquivo existente muda.

Três consequências que valem ser ditas em voz alta:

**Isso é um registro, não um criador.** A factory devolve os beans singleton do contexto,
não instâncias novas. Aqui não faz diferença porque as implementações não têm estado — e,
na prática, é o que você quer: um `NotificadorEmail` de verdade precisa de um
`JavaMailSender` injetado, e `new NotificadorEmail()` não teria como dar um a ele. Se você
realmente precisar de uma instância por chamada, a mesma estrutura funciona com
`Map<TipoNotificacao, Supplier<Notificador>>` guardando `NotificadorEmail::new`.

**Perdemos a checagem em tempo de compilação.** O `switch` exaustivo quebrava a compilação
ao adicionar `PUSH` ao enum sem tratá-lo. O mapa não: compila e falha em execução, com o
`IllegalArgumentException` acima. A rede de proteção passa a ser o teste do item 6, que
percorre todos os valores do enum contra o contexto real do Spring.

**A validação do tipo mora aqui.** Quem consome o tipo é a factory, então é ela que
garante o contrato. O service não precisa repetir esse check.

Duas implementações declarando o mesmo `tipo()` fazem o `Collectors.toMap` estourar
`IllegalStateException` — na subida do contexto, não em produção.

### 4. `NotificadorService` recebe a factory por construtor

```java
@Service
public class NotificadorService {

    private final NotificadorFactory notificadorFactory;

    public NotificadorService(NotificadorFactory notificadorFactory) {
        this.notificadorFactory = notificadorFactory;
    }

    public void notificar(TipoNotificacao tipoNotificacao, String mensagem) {
        Notificador notificador = notificadorFactory.criarNotificador(tipoNotificacao);
        notificador.notificar(mensagem);
    }
}
```

O construtor vazio que não fazia nada saiu. O service **não referencia nenhuma classe
concreta** — só `NotificadorFactory` e `Notificador` — e a injeção por construtor deixa
isso explícito no tipo, além de tornar o teste trivial (item 6).

Com `@Service` e `@Component`, o pacote inteiro passa a ser gerenciado pelo Spring. Antes
não havia uma anotação sequer aqui: nada construía o `NotificadorService`, e o exemplo só
existia dentro dos testes.

### 5. `System.out.println` → SLF4J

```java
private static final Logger log = LoggerFactory.getLogger(NotificadorEmail.class);

log.info("Enviando notificação por email: {}", mensagem);
```

O Spring Boot já traz o SLF4J. Ganha-se nível de log, appenders e formatação com `{}`
(que só monta a string se aquele nível estiver ativo).

### 6. Testes sem `mockConstruction`

O teste anterior precisava interceptar o operador `new`:

```java
// ANTES
try (MockedConstruction<NotificadorEmail> mocked = Mockito.mockConstruction(NotificadorEmail.class)) {
    underTest.notificar(TipoNotificacao.EMAIL, mensagem);
    Assertions.assertEquals(1, mocked.constructed().size());
    Mockito.verify(mocked.constructed().get(0)).notificarEmail(mensagem);
}
```

Isso afirmava que *o service chamou `new`* — um detalhe de implementação. Trocar a
instanciação por um cache ou um bean quebraria o teste sem que o comportamento mudasse.
A necessidade desse recurso era, ela própria, o sintoma do acoplamento.

Com a factory injetada, vira mock comum — e contra a **interface**, não contra a classe
concreta:

```java
// DEPOIS
Notificador notificador = Mockito.mock(Notificador.class);
Mockito.when(notificadorFactory.criarNotificador(TipoNotificacao.EMAIL)).thenReturn(notificador);

underTest.notificar(TipoNotificacao.EMAIL, "Ola mundo");

Mockito.verify(notificador).notificar("Ola mundo");
```

Havia também um teste que passava e não afirmava nada — `underTest.notificar(null, ...)`
com a factory mockada. O mock devolve `null` em vez de aplicar o `requireNonNull` real, e
o service estourava `NullPointerException` na linha seguinte: o teste **falhava**, e por um
motivo diferente do que o nome prometia. Validação de entrada da factory se testa contra a
factory de verdade, sem mock.

Hoje a cobertura está dividida em três classes:

| Classe de teste | Cobre |
|---|---|
| `NotificadorServiceTest` | delegação para a factory e propagação do erro quando o tipo não resolve |
| `NotificadorFactoryTest` | tipo correto para EMAIL e SMS, tipo nulo, tipo sem notificador, tipos duplicados |
| `NotificadorFactorySpringTest` | **todos** os valores do enum resolvem no contexto real do Spring |

Essa última é a rede de proteção que substitui o `switch` exaustivo do item 3:

```java
@SpringBootTest
class NotificadorFactorySpringTest {

    @Autowired
    private NotificadorFactory notificadorFactory;

    @Test
    void todoTipoDeNotificacaoDeveTerUmNotificadorRegistrado() {
        for (TipoNotificacao tipo : TipoNotificacao.values()) {
            assertThat(notificadorFactory.criarNotificador(tipo))
                    .as("notificador para o tipo %s", tipo)
                    .isNotNull();
        }
    }
}
```

Adicionar `PUSH` ao enum sem escrever o `NotificadorPush` não quebra mais a compilação —
quebra **este teste**, com o nome do tipo faltante na mensagem. É uma troca consciente:
saímos de uma garantia de compilação para uma garantia de teste, e em troca o OCP fecha.
Note que ela roda contra o contexto do Spring: cobre não só a factory, mas o fato de cada
implementação estar de fato anotada e visível para o component scan.

---

## O que isso muda na prática

Adicionar notificação por **PUSH** hoje exige:

1. `PUSH` no enum `TipoNotificacao`
2. `NotificadorPush implements Notificador`, anotado com `@Component`, declarando `tipo()`

Só isso. **Nenhum arquivo existente muda** — nem a factory, nem o service, nem os testes.
O `NotificadorFactorySpringTest` já cobre o tipo novo automaticamente, e é ele quem
reclama se você fizer o passo 1 e esquecer o passo 2.

### SOLID

- **SRP** — o service envia; a factory escolhe. Antes, uma classe só fazia as duas coisas.
- **DIP** — o service depende de `Notificador` e `NotificadorFactory`, nunca de `NotificadorEmail`/`NotificadorSMS`.
- **OCP** — fechado para modificação, aberto para extensão: canal novo é arquivo novo.

---

## Rodando

```bash
./mvnw test          # 2 testes no estado atual; 9 depois da refatoração
./mvnw spring-boot:run
```

---

## Próximos passos

- **Validação da mensagem.** Hoje `notificar(EMAIL, null)` produz um alegre
  `"Enviando notificação por email: null"`. A regra é do service, porque vale para
  qualquer canal — falta decidir se ela entra no exemplo ou se distrai do padrão.
- **Typo no pacote.** É `com.design.pattenrs` (falta o `r`: `patterns`). Está em todos os
  arquivos; barato de corrigir agora, caro depois que outros padrões entrarem.
- **`DesignPatternersVideosApplicationTests` está vazia** — tem `@SpringBootTest` mas
  nenhum método `@Test`, então não valida o carregamento do contexto. Falta um
  `@Test void contextLoads() {}`.
- **Aviso do Mockito.** O Mockito se auto-anexa como agente para o `inline-mock-maker` e
  avisa que isso deixará de funcionar em JDKs futuros. Some ao declarar o agente
  explicitamente no `maven-surefire-plugin`.
- **Nomes divergentes no roteiro.** O `README-FACTORY.md` usa `NotificacaoService` /
  `NotificacaoEmailService`, enquanto o código usa `NotificadorService` /
  `NotificadorEmail`. Vale alinhar antes de gravar, para o vídeo bater com o repositório.
