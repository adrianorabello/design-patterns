import {Line, Rect, Txt, makeScene2D} from '@motion-canvas/2d';
import {
  Reference,
  all,
  createRef,
  delay,
  easeInOutCubic,
  sequence,
  waitFor,
} from '@motion-canvas/core';

const BG = '#0F1117';
const SURFACE = '#181C26';
const BORDER = '#2E3546';
const TEXT = '#E6E9F0';
const MUTED = '#8B94A8';
const BLUE = '#5B9DFF';
const PURPLE = '#C08CFF';
const GREEN = '#2FD6A2';
const RED = '#FF6B6B';

const MONO = '"JetBrains Mono", "SF Mono", Menlo, monospace';
const SANS = 'Inter, "Helvetica Neue", Arial, sans-serif';

// Colunas do diagrama, na ordem em que a chamada caminha:
// service -> factory -> abstracao -> implementacao.
const X_SERVICE = -720;
const X_FACTORY = -180;
const X_ABSTRACAO = 270;
const X_BUS = 480;
const X_IMPL = 720;

// As tres vagas de implementacao. A terceira nasce vazia: e onde o
// NotificadorPush entra sem ninguem abrir o service nem a factory.
const SLOTS = [-220, 0, 220];

// No "antes" existem so dois canais, e eles ficam centrados.
const SLOTS_ANTES = [-110, 110];

interface CaixaOpts {
  titulo: string;
  subtitulo?: string;
  destaque: string;
  x: number;
  y: number;
  largura?: number;
  altura?: number;
}

function caixa(
  rect: Reference<Rect>,
  titulo: Reference<Txt>,
  subtitulo: Reference<Txt>,
  opts: CaixaOpts,
) {
  return (
    <Rect
      ref={rect}
      x={opts.x}
      y={opts.y}
      width={opts.largura ?? 360}
      height={opts.altura ?? 100}
      radius={14}
      fill={SURFACE}
      stroke={opts.destaque}
      lineWidth={2}
      opacity={0}
      layout
      direction={'column'}
      alignItems={'center'}
      justifyContent={'center'}
      gap={6}
      padding={16}
    >
      <Txt
        ref={titulo}
        text={opts.titulo}
        fill={TEXT}
        fontSize={28}
        fontFamily={MONO}
      />
      <Txt
        ref={subtitulo}
        text={opts.subtitulo ?? ''}
        fill={MUTED}
        fontSize={20}
        fontFamily={MONO}
      />
    </Rect>
  );
}

// Liga duas colunas contornando pelo barramento, para as setas nao
// cruzarem as caixas quando mudam de altura.
function cotovelo(
  de: [number, number],
  para: [number, number],
): [number, number][] {
  return de[1] === para[1]
    ? [de, para]
    : [de, [X_BUS, de[1]], [X_BUS, para[1]], para];
}

export default makeScene2D(function* (view) {
  view.fill(BG);

  const titulo = createRef<Txt>();
  const legenda = createRef<Txt>();
  const diagrama = createRef<Rect>();

  view.add(
    <>
      <Txt
        ref={titulo}
        y={-450}
        text={'ANTES — o service conhece cada canal e ainda decide qual usar'}
        fill={MUTED}
        fontSize={34}
        fontFamily={SANS}
        opacity={0}
      />
      <Txt
        ref={legenda}
        y={430}
        text={''}
        fill={MUTED}
        fontSize={28}
        fontFamily={SANS}
        opacity={0}
      />
      <Rect ref={diagrama} />
    </>,
  );

  // ---------------------------------------------------------------- ATO 1
  // O ponto de partida: duas dependencias concretas e um switch escolhendo.

  const service = createRef<Rect>();
  const serviceTitulo = createRef<Txt>();
  const serviceSub = createRef<Txt>();

  const canais = [
    {titulo: 'NotificadorEmail', metodo: 'enviarNotificacaoEmail()'},
    {titulo: 'NotificadorSMS', metodo: 'enviarNotificacaoSMS()'},
  ].map(dados => ({
    ...dados,
    rect: createRef<Rect>(),
    txt: createRef<Txt>(),
    sub: createRef<Txt>(),
  }));

  const chave = createRef<Rect>();
  const chaveTitulo = createRef<Txt>();
  const chaveSub = createRef<Txt>();

  diagrama().add(
    <>
      {caixa(service, serviceTitulo, serviceSub, {
        titulo: 'NotificadorService',
        subtitulo: 'notificar(tipo, msg)',
        destaque: BLUE,
        x: X_SERVICE,
        y: 0,
        largura: 380,
        altura: 130,
      })}
      {caixa(chave, chaveTitulo, chaveSub, {
        titulo: 'switch (tipo)',
        subtitulo: 'sem default',
        destaque: RED,
        x: X_SERVICE,
        y: 170,
        largura: 260,
        altura: 90,
      })}
    </>,
  );

  canais.forEach((canal, i) =>
    diagrama().add(
      caixa(canal.rect, canal.txt, canal.sub, {
        titulo: canal.titulo,
        subtitulo: canal.metodo,
        destaque: BORDER,
        x: X_IMPL,
        y: SLOTS_ANTES[i],
      }),
    ),
  );

  const diretas = canais.map(() => createRef<Line>());

  canais.forEach((_, i) =>
    diagrama().add(
      <Line
        ref={diretas[i]}
        points={[
          [X_SERVICE + 190, 0],
          [X_IMPL - 180, SLOTS_ANTES[i]],
        ]}
        stroke={BORDER}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />,
    ),
  );

  yield* all(titulo().opacity(1, 0.6), service().opacity(1, 0.6));
  yield* waitFor(0.3);
  yield* sequence(
    0.18,
    ...canais.map((canal, i) =>
      all(canal.rect().opacity(1, 0.4), diretas[i]().end(1, 0.5, easeInOutCubic)),
    ),
  );

  yield* all(
    legenda().text('Duas dependencias no construtor — e o proprio service escolhendo.', 0),
    legenda().opacity(1, 0.5),
    chave().opacity(1, 0.5),
  );
  yield* waitFor(1);

  // O acoplamento fica em vermelho: e ele que o padrao ataca.
  yield* all(...diretas.map(linha => linha().stroke(RED, 0.5)));
  yield* legenda().text(
    'Repare nos nomes: enviarNotificacaoEmail e enviarNotificacaoSMS.',
    0.5,
  );
  yield* waitFor(1.3);
  yield* legenda().text(
    'Sem metodo em comum, nao existe tipo capaz de guardar "um ou outro".',
    0.5,
  );
  yield* waitFor(1.2);

  // ---------------------------------------------------------------- ATO 2
  // A falha silenciosa: um canal novo entra e a mensagem some.

  const fantasma = createRef<Rect>();
  const fantasmaTitulo = createRef<Txt>();
  const fantasmaSub = createRef<Txt>();
  const perdida = createRef<Line>();
  const aviso = createRef<Txt>();

  diagrama().add(
    <>
      {caixa(fantasma, fantasmaTitulo, fantasmaSub, {
        titulo: 'PUSH',
        subtitulo: 'sem case no switch',
        destaque: BORDER,
        x: X_IMPL,
        y: 320,
      })}
      <Line
        ref={perdida}
        points={[
          [X_SERVICE + 190, 60],
          [X_IMPL - 180, 320],
        ]}
        stroke={RED}
        lineWidth={5}
        end={0}
      />
      <Txt
        ref={aviso}
        x={-140}
        y={250}
        text={'mensagem perdida'}
        fill={RED}
        fontSize={28}
        fontFamily={SANS}
        opacity={0}
      />
    </>,
  );

  yield* all(
    titulo().text('ANTES — o canal novo entra e a mensagem some', 0.6),
    legenda().text('Chega o PUSH no enum. Ninguem lembra do switch.', 0.4),
  );
  yield* all(fantasma().opacity(0.5, 0.5), chave().stroke(RED, 0.3));

  // O pulso morre no meio do caminho: nao envia, nao loga, nao estoura.
  yield* perdida().end(0.45, 0.7, easeInOutCubic);
  yield* all(perdida().opacity(0, 0.5), aviso().opacity(1, 0.4));
  yield* legenda().text(
    'switch sem default: nao envia, nao loga, nao lanca excecao.',
    0.5,
  );
  yield* waitFor(1.4);

  // ---------------------------------------------------------------- ATO 3
  // O primeiro passo nao e a factory. E a abstracao.

  const abstracao = createRef<Rect>();
  const abstracaoTitulo = createRef<Txt>();
  const abstracaoSub = createRef<Txt>();

  diagrama().add(
    caixa(abstracao, abstracaoTitulo, abstracaoSub, {
      titulo: 'Notificador',
      subtitulo: 'tipo() / notificar()',
      destaque: PURPLE,
      x: X_ABSTRACAO,
      y: 0,
      largura: 300,
      altura: 110,
    }),
  );

  yield* all(
    titulo().text('DEPOIS — o primeiro passo e a abstracao, nao a factory', 0.6),
    legenda().text('Todo canal faz a mesma coisa: recebe a mensagem e envia.', 0.4),
    aviso().opacity(0, 0.3),
    fantasma().opacity(0, 0.4),
    ...diretas.map(linha => all(linha().end(0, 0.6), linha().opacity(0, 0.6))),
  );

  yield* abstracao().opacity(1, 0.5);
  yield* legenda().text('Extrai o contrato: tipo() para se identificar, notificar() para agir.', 0.5);
  yield* waitFor(0.9);

  // Os canais assinam o contrato: mesmo lugar, nomes que finalmente batem.
  yield* all(
    ...canais.map((canal, i) =>
      all(
        canal.rect().position.y(SLOTS[i], 0.7, easeInOutCubic),
        canal.sub().text('notificar(msg)', 0.5),
        canal.rect().stroke(GREEN, 0.5),
      ),
    ),
  );

  const contratos = canais.map(() => createRef<Line>());

  canais.forEach((_, i) =>
    diagrama().add(
      <Line
        ref={contratos[i]}
        points={cotovelo([X_ABSTRACAO + 150, 0], [X_IMPL - 180, SLOTS[i]])}
        radius={16}
        stroke={BORDER}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />,
    ),
  );

  yield* all(
    legenda().text('Agora as implementacoes sao intercambiaveis.', 0.4),
    sequence(0.14, ...contratos.map(linha => linha().end(1, 0.5, easeInOutCubic))),
  );
  yield* waitFor(1);

  // ---------------------------------------------------------------- ATO 4
  // A factory entra e centraliza a decisao num lugar so.

  const factory = createRef<Rect>();
  const factoryTitulo = createRef<Txt>();
  const factorySub = createRef<Txt>();
  const pedido = createRef<Line>();
  const entrega = createRef<Line>();
  const nota = createRef<Txt>();

  diagrama().add(
    <>
      {caixa(factory, factoryTitulo, factorySub, {
        titulo: 'NotificadorFactory',
        subtitulo: 'Map<TipoNotificacao, Notificador>',
        destaque: PURPLE,
        x: X_FACTORY,
        y: 0,
        largura: 440,
        altura: 130,
      })}
      <Line
        ref={pedido}
        points={[
          [X_SERVICE + 190, 0],
          [X_FACTORY - 230, 0],
        ]}
        stroke={PURPLE}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />
      <Line
        ref={entrega}
        points={[
          [X_FACTORY + 230, 0],
          [X_ABSTRACAO - 160, 0],
        ]}
        stroke={PURPLE}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />
      <Txt
        ref={nota}
        x={X_FACTORY}
        y={170}
        text={'o Spring injeta List<Notificador> — a factory so indexa por tipo'}
        fill={MUTED}
        fontSize={24}
        fontFamily={SANS}
        opacity={0}
      />
    </>,
  );

  yield* all(
    titulo().text('DEPOIS — a decisao mora num lugar so', 0.6),
    legenda().text('criarNotificador(tipo) devolve a abstracao pronta.', 0.4),
  );

  // O switch sai de cena junto com o acoplamento que ele sustentava.
  yield* all(
    chave().opacity(0, 0.5),
    chave().position.y(260, 0.5),
    factory().opacity(1, 0.5),
  );
  yield* all(
    pedido().end(1, 0.5, easeInOutCubic),
    delay(0.2, entrega().end(1, 0.5, easeInOutCubic)),
  );
  yield* all(
    serviceSub().text('uma dependencia, zero switch', 0.5),
    service().stroke(GREEN, 0.4),
    nota().opacity(1, 0.5),
  );
  yield* waitFor(1.2);

  // O pedido percorre a cadeia inteira: service -> factory -> abstracao -> canal.
  const trechos = [
    [
      [X_SERVICE + 190, 0],
      [X_FACTORY - 230, 0],
    ],
    [
      [X_FACTORY + 230, 0],
      [X_ABSTRACAO - 160, 0],
    ],
    cotovelo([X_ABSTRACAO + 150, 0], [X_IMPL - 180, SLOTS[0]]),
  ] as [number, number][][];

  const pulsos = trechos.map(() => createRef<Line>());

  trechos.forEach((pontos, i) =>
    diagrama().add(
      <Line
        ref={pulsos[i]}
        points={pontos}
        radius={16}
        stroke={GREEN}
        lineWidth={5}
        start={0}
        end={0}
      />,
    ),
  );

  // Cabeca avanca, rabo persegue: da a leitura de algo viajando pela cadeia.
  function* correr(pulso: Reference<Line>) {
    yield* all(pulso().end(1, 0.5), delay(0.25, pulso().start(1, 0.5)));
  }

  yield* legenda().text('notificar(EMAIL, msg) — o service nem sabe quem chegou.', 0.4);
  yield* all(
    delay(0.5, factory().stroke(GREEN, 0.3)),
    sequence(0.45, ...pulsos.map(pulso => correr(pulso))),
  );
  yield* all(
    factory().stroke(PURPLE, 0.4),
    // start e end voltam juntos: so zerar o start deixaria a linha inteira acesa.
    ...pulsos.map(pulso => all(pulso().start(0, 0), pulso().end(0, 0))),
  );
  yield* waitFor(0.8);

  // ---------------------------------------------------------------- ATO 5
  // Extensao sem modificacao: o canal novo se registra sozinho.

  const push = createRef<Rect>();
  const pushTitulo = createRef<Txt>();
  const pushSub = createRef<Txt>();
  const contratoPush = createRef<Line>();
  const selo = createRef<Txt>();

  diagrama().add(
    <>
      {caixa(push, pushTitulo, pushSub, {
        titulo: 'NotificadorPush',
        subtitulo: 'notificar(msg)',
        destaque: GREEN,
        x: X_IMPL + 520,
        y: SLOTS[2],
      })}
      <Line
        ref={contratoPush}
        points={cotovelo([X_ABSTRACAO + 150, 0], [X_IMPL - 180, SLOTS[2]])}
        radius={16}
        stroke={BORDER}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />
      <Txt
        ref={selo}
        x={X_SERVICE}
        y={130}
        text={'nenhuma linha mudou aqui'}
        fill={GREEN}
        fontSize={26}
        fontFamily={SANS}
        opacity={0}
      />
    </>,
  );

  yield* all(
    titulo().text('DEPOIS — o canal novo se registra sozinho', 0.6),
    legenda().text('Uma classe nova que implementa Notificador. So isso.', 0.4),
    nota().opacity(0, 0.3),
  );
  yield* all(
    push().opacity(1, 0.4),
    push().position.x(X_IMPL, 0.7, easeInOutCubic),
  );
  yield* all(
    contratoPush().end(1, 0.5, easeInOutCubic),
    delay(
      0.2,
      all(
        factory().stroke(GREEN, 0.4),
        service().stroke(GREEN, 0.4),
        selo().opacity(1, 0.5),
      ),
    ),
  );
  yield* legenda().text(
    'O Spring acha o bean, a factory indexa pelo tipo() — construtor intacto.',
    0.5,
  );
  yield* waitFor(1.4);

  // O contraste com o ato 2: agora o tipo desconhecido grita.
  yield* all(
    titulo().text('DEPOIS — tipo desconhecido para de passar batido', 0.5),
    legenda().text('Sem entrada no Map, a factory lanca IllegalArgumentException.', 0.5),
    selo().text('em vez do silencio de antes', 0.4),
    factory().stroke(RED, 0.4),
  );
  yield* waitFor(1.6);
  yield* factory().stroke(PURPLE, 0.4);

  // ---------------------------------------------------------------- ATO 6
  // Aplicabilidade: o padrao tambem da pra usar errado.

  const vale = createRef<Rect>();
  const custa = createRef<Rect>();

  const linhasVale = [
    'a escolha ja se repete em mais de um lugar',
    'o conjunto de implementacoes cresce',
    'voce quer erro claro para o tipo invalido',
  ];

  const linhasCusta = [
    'existe uma implementacao so',
    'a escolha vive num ponto so e nao cresce',
    'a factory vira mais uma camada pra navegar',
  ];

  function cartao(
    rect: Reference<Rect>,
    cabecalho: string,
    linhas: string[],
    destaque: string,
    x: number,
  ) {
    return (
      <Rect
        ref={rect}
        x={x}
        y={30}
        width={760}
        height={330}
        radius={16}
        fill={SURFACE}
        stroke={destaque}
        lineWidth={2}
        opacity={0}
        layout
        direction={'column'}
        alignItems={'start'}
        justifyContent={'center'}
        gap={22}
        padding={44}
      >
        <Txt text={cabecalho} fill={destaque} fontSize={32} fontFamily={MONO} />
        {linhas.map(linha => (
          <Txt text={linha} fill={MUTED} fontSize={26} fontFamily={SANS} />
        ))}
      </Rect>
    );
  }

  view.add(
    <>
      {cartao(vale, 'VALE A PENA', linhasVale, GREEN, -410)}
      {cartao(custa, 'OVERENGINEERING', linhasCusta, RED, 410)}
    </>,
  );

  yield* all(
    titulo().text('APLICABILIDADE — padrao nao e regra', 0.6),
    legenda().opacity(0, 0.4),
    diagrama().opacity(0, 0.6),
  );
  yield* sequence(0.25, vale().opacity(1, 0.5), custa().opacity(1, 0.5));
  yield* all(
    legenda().text(
      'O objetivo nao e ter mais classes. E deixar explicito onde a decisao acontece.',
      0,
    ),
    legenda().opacity(1, 0.5),
  );
  yield* waitFor(2.5);
});
