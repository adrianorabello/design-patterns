# Roteiro — Design Pattern Factory com Java e Spring Boot

**Duração alvo:** menos de 6 minutos
**Formato:** narração pronta para gravar + indicação do que aparece na tela

---

## 0:00 – 0:40 — Introdução

**Tela:** você falando na câmera. Aos ~15s, entra um trecho borrado de código cheio de `if/else` como fundo.

> **Narração:**
>
> Você já teve uma classe cheia de `if` e `else` só pra decidir qual implementação usar?
>
> Aquele método que começou com dois casos, depois virou três, depois cinco… e agora ninguém quer mexer.
>
> Hoje eu quero te mostrar como o padrão **Factory** resolve isso.
>
> A gente vai partir de um código real, que funciona, e ir evoluindo passo a passo até chegar no Factory.
>
> E no final eu vou te falar uma coisa importante: quando **não** vale a pena usar esse padrão. Porque Factory também dá pra usar errado.
>
> Bora ver o código.

---

## 0:40 – 1:40 — O código inicial

**Tela:** o `NotificacaoService` completo, em tela cheia. Destacar (highlight) o bloco de `if/else` enquanto você fala dele.

```java
@Service
public class NotificacaoService {

    private final NotificacaoEmailService emailService;
    private final NotificacaoSMSService smsService;
    private final NotificacaoPushService pushService;

    public NotificacaoService(
            NotificacaoEmailService emailService,
            NotificacaoSMSService smsService,
            NotificacaoPushService pushService) {
        this.emailService = emailService;
        this.smsService = smsService;
        this.pushService = pushService;
    }

    public void notificar(String tipo, String mensagem) {

        if (tipo.equals("EMAIL")) {
            emailService.enviar(mensagem);
        } else if (tipo.equals("SMS")) {
            smsService.enviar(mensagem);
        } else if (tipo.equals("PUSH")) {
            pushService.enviar(mensagem);
        }
    }
}
```

> **Narração:**
>
> Esse é o cenário: um serviço que envia notificação por Email, SMS ou Push.
>
> E olha, esse código **funciona**. Não tem nada de errado em ter escrito isso. Provavelmente você já escreveu algo parecido, eu já.
>
> Mas repara em duas coisas.
>
> Primeiro: o `NotificacaoService` conhece **todas** as implementações concretas. Ele injeta as três, uma por uma.
>
> Segundo: ele também é quem **decide** qual usar.
>
> Ou seja, ele faz dois trabalhos ao mesmo tempo: escolher e enviar.
>
> Agora imagina que amanhã entra WhatsApp. Depois Telegram. Depois notificação interna no sistema.
>
> Cada tipo novo mexe no construtor, mexe no `if`, e mexe no teste dessa classe. Uma classe que, na teoria, só deveria "notificar".

---

## 1:40 – 2:30 — Criando uma abstração

**Tela:** primeiro a interface sozinha, depois as três implementações aparecendo uma embaixo da outra.

```java
public interface Notificador {

    void enviar(String mensagem);
}
```

```java
@Service
public class NotificacaoEmailService implements Notificador {

    @Override
    public void enviar(String mensagem) {
        System.out.println("Enviando EMAIL: " + mensagem);
    }
}
```

```java
@Service
public class NotificacaoSMSService implements Notificador {

    @Override
    public void enviar(String mensagem) {
        System.out.println("Enviando SMS: " + mensagem);
    }
}
```

```java
@Service
public class NotificacaoPushService implements Notificador {

    @Override
    public void enviar(String mensagem) {
        System.out.println("Enviando PUSH: " + mensagem);
    }
}
```

> **Narração:**
>
> O primeiro passo nem é o Factory. É criar uma **abstração**.
>
> Repara: todo mundo ali faz a mesma coisa — recebe uma mensagem e envia. Muda só o canal.
>
> Então a gente extrai isso numa interface: `Notificador`, com um método `enviar`.
>
> E cada serviço passa a implementar essa interface.
>
> Isso é programar orientado a interface. Quem chama não precisa saber se é Email, SMS ou Push. Ele só precisa de "alguma coisa que sabe enviar".
>
> E isso já muda o jogo: agora as três implementações são **intercambiáveis**.

---

## 2:30 – 3:40 — O Factory

**Tela:** o `NotificacaoFactory` completo. Depois um card curto com o texto: *"Aqui o Factory não usa `new` — quem cria os beans é o Spring."*

```java
@Component
public class NotificacaoFactory {

    private final NotificacaoEmailService emailService;
    private final NotificacaoSMSService smsService;
    private final NotificacaoPushService pushService;

    public NotificacaoFactory(
            NotificacaoEmailService emailService,
            NotificacaoSMSService smsService,
            NotificacaoPushService pushService) {

        this.emailService = emailService;
        this.smsService = smsService;
        this.pushService = pushService;
    }

    public Notificador criar(String tipo) {

        return switch (tipo) {
            case "EMAIL" -> emailService;
            case "SMS" -> smsService;
            case "PUSH" -> pushService;

            default -> throw new IllegalArgumentException(
                    "Tipo de notificação não suportado: " + tipo
            );
        };
    }
}
```

> **Narração:**
>
> Agora sim, o Factory.
>
> Ele é um `@Component`, recebe as três implementações e expõe um método: `criar`.
>
> Você passa o tipo, ele te devolve um `Notificador`. E se o tipo não existir, ele estoura uma exceção clara — em vez de simplesmente não fazer nada, que era o que acontecia antes com o `if/else`.
>
> E aqui tem um detalhe que confunde bastante gente.
>
> Nesse exemplo com Spring, o Factory **não está criando objeto com `new`**. Quem cria e gerencia os beans é o próprio Spring.
>
> Então qual é o papel dele aqui? **Centralizar a decisão** de qual implementação usar.
>
> É um lugar só, na aplicação inteira, que sabe que a string "EMAIL" corresponde ao `NotificacaoEmailService`.
>
> E isso é ouro. Porque essa regra de escolha é exatamente o tipo de coisa que se espalha pela aplicação sem ninguém perceber.

---

## 3:40 – 4:30 — O novo NotificacaoService

**Tela:** o serviço novo. Depois o diagrama "antes" e "depois" lado a lado.

```java
@Service
public class NotificacaoService {

    private final NotificacaoFactory factory;

    public NotificacaoService(NotificacaoFactory factory) {
        this.factory = factory;
    }

    public void notificar(String tipo, String mensagem) {

        Notificador notificador = factory.criar(tipo);

        notificador.enviar(mensagem);
    }
}
```

**Tela — diagrama antes:**

```text
Sem Factory:

NotificacaoService
 ├── conhece Email
 ├── conhece SMS
 ├── conhece Push
 └── decide qual utilizar
```

**Tela — diagrama depois:**

```text
NotificacaoService
        ↓
NotificacaoFactory
        ↓
     Notificador
     /    |    \
 Email   SMS   Push
```

> **Narração:**
>
> E olha como o serviço ficou.
>
> Uma dependência. Duas linhas no método. Zero `if`.
>
> Compara com o de antes: três dependências no construtor e uma cadeia de `if/else`.
>
> Nesse desenho aqui, o serviço conhecia as três implementações e ainda decidia qual usar.
>
> E agora ele só conversa com o Factory. E o que ele recebe de volta é a abstração `Notificador` — ele nem sabe qual das três chegou.
>
> Repara que o acoplamento caiu bastante. Se amanhã entrar WhatsApp, esse serviço aqui **não muda uma linha**.
>
> E testar ficou mais simples: você mocka um Factory, devolve um `Notificador` falso, e pronto.

---

## 4:30 – 5:20 — SOLID na prática

**Tela:** três cards curtos aparecendo em sequência — **SRP**, **DIP**, **OCP**. No card do OCP, dar highlight no `switch` do Factory.

> **Narração:**
>
> Vamos amarrar isso com SOLID, mas rapidinho e direto no código.
>
> **Single Responsibility.** O `NotificacaoService` agora tem um trabalho só: enviar a notificação. Escolher a implementação virou responsabilidade do Factory. Cada um com a sua função.
>
> **Dependency Inversion.** O serviço depende da abstração `Notificador`, não das classes concretas. Ele trabalha com o contrato, não com o detalhe.
>
> E o **Open/Closed**? Aqui eu preciso ser honesto com você.
>
> A gente melhorou muito a organização, mas o `switch` dentro do Factory **ainda precisa ser alterado** quando aparecer um tipo novo.
>
> Então não, esse exemplo não atende o OCP por completo. Ele só concentrou a mudança em um lugar previsível, em vez de espalhar.
>
> Dá pra ir além, com um `Map` ou registro automático das implementações. Mas isso é assunto pra outro vídeo — não vamos complicar o exemplo aqui.

---

## 5:20 – 6:00 — Quando usar (e quando não usar)

**Tela:** você na câmera. Ao fundo, um card com duas colunas: *"Vale a pena"* × *"Overengineering"*.

> **Narração:**
>
> Pra fechar, o mais importante: Design Pattern **não é regra**. Não é algo que você tem que usar sempre.
>
> Factory faz sentido quando existe uma lógica de escolha ou de criação que já está ficando complexa, ou começando a se espalhar pela aplicação.
>
> Se você tem uma implementação só, ou uma escolha simples que vive num lugar só e não cresce, colocar um Factory ali só adiciona uma camada a mais pra você navegar. Isso é overengineering.
>
> O objetivo do padrão não é ter mais classes. É deixar **explícito** onde a decisão acontece — e tirar essa decisão de quem só queria fazer o trabalho.
>
> Se isso te ajudou, deixa o like e comenta qual padrão você quer ver no próximo.
>
> Valeu, e até a próxima!

---

## Checklist de gravação

- [ ] Código com fonte grande, tema escuro, sem barra lateral da IDE
- [ ] Highlight animado no bloco de `if/else` (0:40) e no `switch` do Factory (5:00)
- [ ] Diagramas "antes × depois" lado a lado em 4:10
- [ ] Cortes secos entre as seções para manter o ritmo
- [ ] Tempo total: manter abaixo de 5:50 para folga na edição
