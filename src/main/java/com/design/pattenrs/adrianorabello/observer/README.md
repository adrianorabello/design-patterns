# Observer — Os problemas que ele resolve

> Roteiro / transcript de **5 minutos**.
> Este vídeo é **só sobre a dor**: o cenário, os problemas e o que ganhamos ao resolvê-los.
> **A aplicação do padrão fica para o próximo vídeo.**

Código de apoio: `observer/antes/pedido`

---

## [0:00 — 0:30] Abertura

Toda aplicação que cresce chega no mesmo ponto: **uma coisa acontece no sistema e várias outras precisam acontecer por causa dela.**

O pedido foi pago. E aí? Notifica o cliente. Reserva o estoque. Registra a auditoria. Semana que vem, emite a nota fiscal. No mês seguinte, manda uma métrica pro dashboard. Depois integra com o ERP.

Nos próximos cinco minutos eu quero te mostrar como esse crescimento perfeitamente normal apodrece uma classe — e qual padrão existe justamente pra isso. Hoje a gente olha só os problemas. Aplicar o Observer é assunto do próximo vídeo.

---

## [0:30 — 1:15] O cenário

Olha o código que eu tenho aqui. Um `PedidoApplicationService`, com um método `pagarPedido`:

```java
public void pagarPedido(Pedido pedido) {

    pedido.pagar();

    notificacaoService.enviar(pedido);

    estoqueService.atualizar(pedido);

    auditoriaService.registrar(pedido);
}
```

E olha que é um código **honesto**. Não tem gambiarra, não tem `if` gigante, não tem nada feio. Ele lê de cima pra baixo, você entende em cinco segundos, e ele funciona.

É exatamente por isso que esse código é perigoso: ele parece bom. O problema não está no que ele é hoje — está no que ele vira quando a regra de negócio crescer. E ela **vai** crescer.

---

## [1:15 — 2:00] Problema 1: a classe faz coisas demais

Repara no que essa classe precisa saber pra existir.

Ela sabe que pagar um pedido gera notificação. Sabe que gera movimentação de estoque. Sabe que gera auditoria. Sabe o **nome** de cada serviço, sabe o **método** que cada um expõe, e sabe a **ordem** em que eles são chamados.

Ela tem uma responsabilidade só no papel — "pagar o pedido" — mas na prática tem uma responsabilidade **por consequência**. E cada motivo de mudança dessas outras equipes vira um motivo de mudança **aqui**.

Mudou a assinatura da notificação? Mexe aqui. Estoque virou chamada assíncrona? Mexe aqui. A classe de pedido está sendo puxada por três times que não têm nada a ver com pedido.

---

## [2:00 — 2:45] Problema 2: cada novidade custa uma cirurgia

Agora chega a demanda: "quando o pedido for pago, precisa emitir a nota fiscal".

O que você abre?

Abre o método `pagarPedido` pra adicionar a chamada. Abre o **construtor** pra receber mais uma dependência. Abre **todo mundo que instancia essa classe**, porque o construtor mudou. E abre a **classe de teste**, que agora precisa de mais um mock.

Uma funcionalidade que é, no fundo, "mais um interessado no pagamento" — e você acabou de tocar em quatro lugares e arriscar uma regressão num fluxo que estava funcionando.

Isso é o Open/Closed Principle sendo violado na sua cara: pra **estender** o comportamento, você foi obrigado a **modificar** o código existente. E olha o comentário que eu deixei lá no arquivo, porque essa é a parte que dói:

> *Cada nova consequência do pagamento entra aqui, exigindo alterar esta classe, o construtor e os testes.*

---

## [2:45 — 3:20] Problema 3: os testes viram reféns

Abre o `PedidoApplicationServiceTest` e olha o que ele precisa declarar: três mocks, um pra cada serviço. E tem um teste que faz três `verify` seguidos.

Esse teste não testa **a regra do pagamento**. Ele testa a **lista de dependências da implementação**.

Consequência prática: no dia em que entrar a nota fiscal, um teste que não tem absolutamente nada a ver com nota fiscal vai quebrar — porque o construtor mudou. Teste que quebra por motivo errado é teste em que o time para de confiar. E teste em que o time não confia é teste que o time deleta.

---

## [3:20 — 4:00] Problema 4: fragilidade e domínio contaminado

Tem mais duas coisas escondidas aí.

**Primeira: acoplamento temporal e falha em cascata.** Tudo roda em sequência, no mesmo fluxo. Se o serviço de auditoria estiver fora do ar e estourar uma exceção, o que acontece? O pedido já foi pago — o dinheiro já entrou — mas a operação inteira explode. Uma consequência **secundária** derrubou o efeito **principal**. E ninguém escreveu isso em lugar nenhum: essa regra está implícita na ordem das linhas.

**Segunda: a linguagem está errada.** O negócio diz "quando o pedido é pago, o cliente é avisado e o estoque é reservado". O código diz "chame `enviar`, depois `atualizar`, depois `registrar`". O fato de negócio — *o pedido foi pago* — não existe como conceito no sistema. Existe só uma pilha de chamadas de infraestrutura dentro de uma camada que deveria falar de negócio.

---

## [4:00 — 4:40] O que o Observer se propõe a resolver

O padrão **Observer** ataca exatamente esse desenho. A ideia central é uma inversão simples:

**quem gera o fato não precisa conhecer quem reage a ele.**

O objeto que sofre a mudança apenas **anuncia** que algo aconteceu. Quem se interessa **se inscreve** pra ouvir. Um lado não tem referência ao outro.

O que isso te dá:

- **Extensão sem modificação** — mais um interessado no pagamento não abre a classe de pedido, nem o construtor, nem os testes existentes.
- **Responsabilidade única de verdade** — cada reação vive na sua própria classe, com o seu próprio teste.
- **Testes estáveis e focados** — dá pra testar "o pedido anunciou que foi pago" separado de "o estoque reagiu ao pagamento".
- **Isolamento de falha** — um observador que quebra deixa de ser capaz de derrubar o fluxo principal.
- **O código volta a falar a linguagem do negócio** — o fato "pedido pago" passa a existir explicitamente, em vez de ficar implícito numa sequência de chamadas.

---

## [4:40 — 5:00] Fechamento

Então o resumo é esse: o problema **nunca** foi escrever essas três linhas. O problema é que essas três linhas viram oito, e cada uma delas amarra uma classe de negócio a um pedaço de infraestrutura que não deveria ser problema dela.

Se o seu método cresce toda vez que o negócio ganha uma consequência nova, você não tem um problema de código — você tem um problema de **desenho**. E esse desenho tem nome e tem solução.

No próximo vídeo eu aplico o Observer nesse mesmo código, passo a passo, e a gente compara o antes e o depois.

Te vejo lá.

---

## Diagrama animado

O diagrama que ilustra o padrão aplicado é uma cena [Motion Canvas](https://motioncanvas.io), em `observer/` na raiz do repositório (fora do `src`, é um projeto Node separado).

### Rodar

```bash
cd observer
npm install   # só na primeira vez
npm start
```

Abre em **http://localhost:9000**. Com o editor aberto:

- `espaço` — play/pause
- `shift + espaço` — toca em loop
- arraste o cursor da timeline pra pular direto pra um ato

Hot reload ativo: salvou `src/scenes/observer.tsx`, o navegador atualiza sozinho.

### Exportar o vídeo

Aba **Rendering**, no painel da direita. O plugin `@motion-canvas/ffmpeg` já está configurado, então dá pra sair direto em `.mp4`. O arquivo cai em `observer/output/`.

### O que a cena mostra

Cinco atos, em `observer/src/scenes/observer.tsx`. Os atos 2 a 5 respondem, na ordem, aos quatro problemas narrados acima:

| Ato | Conteúdo | Responde a |
|---|---|---|
| 1 | O desenho atual: o pedido chamando os três serviços | O cenário (`[0:30]`) |
| 2 | O publisher entra no meio; os serviços viram observers | Problema 1 — a classe faz coisas demais |
| 3 | O fato `PedidoPago` viaja e todos reagem em paralelo | Problema 4 — a linguagem do negócio |
| 4 | `NotaFiscalObserver` se pluga sem tocar no pedido | Problema 2 — cada novidade custa uma cirurgia |
| 5 | A auditoria falha e o pagamento sobrevive | Problema 4 — falha em cascata |

### Sincronizar com a narração

O ritmo hoje é `waitFor()` com tempos fixos. Na hora de gravar, troque por `waitUntil('nome-do-evento')`: o Motion Canvas cria um marcador arrastável na timeline do editor, e você casa cada ato com o áudio sem recompilar.

### Nomes usados no diagrama

A cena assume o desenho `Pedido` → `PedidoPago` → `PedidoPagoPublisher` → `PedidoPagoObserver`. O código Java do `depois` ainda não existe — quando existir, vale conferir se os nomes batem com os das caixas.
