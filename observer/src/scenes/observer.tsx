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

// Colunas do diagrama.
const X_PEDIDO = -700;
const X_PUBLISHER = -40;
const X_BUS = 300;
const X_OBSERVER = 640;

// As quatro vagas de observador. A quarta nasce vazia: e onde o
// NotaFiscalObserver entra sem ninguem abrir a classe de pedido.
const SLOTS = [-315, -105, 105, 315];

interface BoxOpts {
  title: string;
  subtitle?: string;
  accent: string;
  x: number;
  y: number;
  width?: number;
  height?: number;
}

function box(rect: Reference<Rect>, title: Reference<Txt>, opts: BoxOpts) {
  const children = [
    <Txt ref={title} text={opts.title} fill={TEXT} fontSize={30} fontFamily={MONO} />,
  ];

  if (opts.subtitle) {
    children.push(
      <Txt text={opts.subtitle} fill={MUTED} fontSize={22} fontFamily={MONO} />,
    );
  }

  return (
    <Rect
      ref={rect}
      x={opts.x}
      y={opts.y}
      width={opts.width ?? 440}
      height={opts.height ?? 100}
      radius={14}
      fill={SURFACE}
      stroke={opts.accent}
      lineWidth={2}
      opacity={0}
      layout
      direction={'column'}
      alignItems={'center'}
      justifyContent={'center'}
      gap={6}
      padding={16}
    >
      {children}
    </Rect>
  );
}

function elbow(
  from: [number, number],
  to: [number, number],
): [number, number][] {
  return from[1] === to[1]
    ? [from, to]
    : [from, [X_BUS, from[1]], [X_BUS, to[1]], to];
}

export default makeScene2D(function* (view) {
  view.fill(BG);

  const titulo = createRef<Txt>();
  const legenda = createRef<Txt>();

  view.add(
    <>
      <Txt
        ref={titulo}
        y={-470}
        text={'ANTES — o pedido conhece cada consequencia'}
        fill={MUTED}
        fontSize={34}
        fontFamily={SANS}
        opacity={0}
      />
      <Txt
        ref={legenda}
        y={440}
        text={''}
        fill={MUTED}
        fontSize={28}
        fontFamily={SANS}
        opacity={0}
      />
    </>,
  );

  // ---------------------------------------------------------------- ATO 1
  // O desenho atual: uma classe de negocio amarrada a tres servicos.

  const pedido = createRef<Rect>();
  const pedidoTitulo = createRef<Txt>();

  const servicos = [
    {titulo: 'NotificacaoService', metodo: 'enviar(pedido)'},
    {titulo: 'EstoqueService', metodo: 'atualizar(pedido)'},
    {titulo: 'AuditoriaService', metodo: 'registrar(pedido)'},
  ].map(dados => ({
    ...dados,
    rect: createRef<Rect>(),
    txt: createRef<Txt>(),
  }));

  view.add(
    box(pedido, pedidoTitulo, {
      title: 'PedidoApplicationService',
      subtitle: 'pagarPedido(pedido)',
      accent: BLUE,
      x: X_PEDIDO,
      y: 0,
      width: 400,
      height: 130,
    }),
  );

  servicos.forEach((servico, i) =>
    view.add(
      box(servico.rect, servico.txt, {
        title: servico.titulo,
        subtitle: servico.metodo,
        accent: BORDER,
        x: X_OBSERVER,
        y: [-210, 0, 210][i],
      }),
    ),
  );

  const diretas = servicos.map((_, i) =>
    createRef<Line>(),
  );

  servicos.forEach((_, i) =>
    view.add(
      <Line
        ref={diretas[i]}
        points={[
          [X_PEDIDO + 200, 0],
          [X_OBSERVER - 220, [-210, 0, 210][i]],
        ]}
        stroke={BORDER}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />,
    ),
  );

  yield* all(titulo().opacity(1, 0.6), pedido().opacity(1, 0.6));
  yield* waitFor(0.3);
  yield* sequence(
    0.15,
    ...servicos.map((servico, i) =>
      all(
        servico.rect().opacity(1, 0.4),
        diretas[i]().end(1, 0.5, easeInOutCubic),
      ),
    ),
  );

  yield* all(
    legenda().text('Tres dependencias no construtor. Cada novidade abre esta classe.', 0),
    legenda().opacity(1, 0.5),
  );
  yield* waitFor(0.8);

  // As setas ficam vermelhas: e este acoplamento que o padrao ataca.
  yield* all(...diretas.map(linha => linha().stroke(RED, 0.5)));
  yield* waitFor(1);

  // ---------------------------------------------------------------- ATO 2
  // Inversao: o pedido para de chamar e passa a anunciar.

  yield* all(
    titulo().text('DEPOIS — o pedido apenas anuncia o fato', 0.6),
    legenda().opacity(0, 0.4),
    ...diretas.map(linha => all(linha().end(0, 0.6), linha().opacity(0, 0.6))),
  );

  const publisher = createRef<Rect>();
  const publisherTitulo = createRef<Txt>();
  const publicacao = createRef<Line>();
  const evento = createRef<Rect>();
  const eventoTitulo = createRef<Txt>();

  view.add(
    <>
      {box(publisher, publisherTitulo, {
        title: 'PedidoPagoPublisher',
        subtitle: 'List<PedidoPagoObserver>',
        accent: PURPLE,
        x: X_PUBLISHER,
        y: 0,
        width: 380,
        height: 130,
      })}
      <Line
        ref={publicacao}
        points={[
          [X_PEDIDO + 200, 0],
          [X_PUBLISHER - 190, 0],
        ]}
        stroke={PURPLE}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />
      {box(evento, eventoTitulo, {
        title: 'PedidoPago',
        accent: PURPLE,
        x: X_PEDIDO + 240,
        y: 0,
        width: 220,
        height: 60,
      })}
    </>,
  );

  // Os servicos viram observadores: mesmo lugar, outro contrato.
  yield* all(
    ...servicos.map((servico, i) =>
      all(
        servico.rect().position.y(SLOTS[i], 0.7, easeInOutCubic),
        servico
          .txt()
          .text(servico.titulo.replace('Service', 'Observer'), 0.5),
        servico.rect().stroke(GREEN, 0.5),
      ),
    ),
  );

  yield* all(publisher().opacity(1, 0.5), publicacao().end(1, 0.6, easeInOutCubic));

  const barramentos = servicos.map(() => createRef<Line>());
  const pulsos = servicos.map(() => createRef<Line>());

  servicos.forEach((_, i) => {
    const pontos = elbow([X_PUBLISHER + 190, 0], [X_OBSERVER - 220, SLOTS[i]]);
    view.add(
      <>
        <Line
          ref={barramentos[i]}
          points={pontos}
          radius={16}
          stroke={BORDER}
          lineWidth={3}
          endArrow
          arrowSize={12}
          end={0}
        />
        <Line
          ref={pulsos[i]}
          points={pontos}
          radius={16}
          stroke={GREEN}
          lineWidth={5}
          start={0}
          end={0}
        />
      </>,
    );
  });

  yield* all(
    legenda().text('Cada interessado se inscreve. Um lado nao referencia o outro.', 0),
    legenda().opacity(1, 0.4),
    sequence(0.12, ...barramentos.map(linha => linha().end(1, 0.5, easeInOutCubic))),
  );
  yield* waitFor(0.8);

  // ---------------------------------------------------------------- ATO 3
  // O evento sai do pedido e chega em todos ao mesmo tempo.

  yield* legenda().text('pedido.pagar() -> publica PedidoPago -> todos reagem', 0.4);

  yield* evento().opacity(1, 0.3);
  yield* evento().position.x(X_PUBLISHER - 240, 0.7, easeInOutCubic);
  yield* all(evento().opacity(0, 0.3), publisher().stroke(GREEN, 0.3));
  yield* all(
    ...pulsos.map(pulso =>
      all(pulso().end(1, 0.6), delay(0.3, pulso().start(1, 0.6))),
    ),
  );
  yield* all(publisher().stroke(PURPLE, 0.4), ...pulsos.map(p => p().start(0, 0)));
  yield* waitFor(0.6);

  // ---------------------------------------------------------------- ATO 4
  // Extensao sem modificacao: entra o quarto interessado.

  const notaFiscal = createRef<Rect>();
  const notaFiscalTitulo = createRef<Txt>();
  const barramentoNota = createRef<Line>();
  const selo = createRef<Txt>();

  const pontosNota = elbow([X_PUBLISHER + 190, 0], [X_OBSERVER - 220, SLOTS[3]]);

  view.add(
    <>
      {box(notaFiscal, notaFiscalTitulo, {
        title: 'NotaFiscalObserver',
        subtitle: 'aoPagar(evento)',
        accent: GREEN,
        x: X_OBSERVER + 500,
        y: SLOTS[3],
      })}
      <Line
        ref={barramentoNota}
        points={pontosNota}
        radius={16}
        stroke={BORDER}
        lineWidth={3}
        endArrow
        arrowSize={12}
        end={0}
      />
      <Txt
        ref={selo}
        x={X_PEDIDO}
        y={110}
        text={'nenhuma linha mudou aqui'}
        fill={GREEN}
        fontSize={26}
        fontFamily={SANS}
        opacity={0}
      />
    </>,
  );

  yield* all(
    titulo().text('DEPOIS — estender sem abrir o que ja funciona', 0.5),
    legenda().text('Mais um interessado: nao toca na classe, no construtor, nem nos testes.', 0.4),
  );
  yield* all(
    notaFiscal().opacity(1, 0.4),
    notaFiscal().position.x(X_OBSERVER, 0.7, easeInOutCubic),
  );
  yield* all(
    barramentoNota().end(1, 0.5, easeInOutCubic),
    delay(0.2, all(pedido().stroke(GREEN, 0.4), selo().opacity(1, 0.5))),
  );
  yield* waitFor(1);

  // ---------------------------------------------------------------- ATO 5
  // Isolamento de falha: a auditoria cai, o pagamento sobrevive.

  const falha = createRef<Txt>();
  view.add(
    <Txt
      ref={falha}
      x={X_OBSERVER}
      y={SLOTS[2] + 78}
      text={'falhou'}
      fill={RED}
      fontSize={24}
      fontFamily={SANS}
      opacity={0}
    />,
  );

  yield* all(
    titulo().text('DEPOIS — a falha fica contida no observador', 0.5),
    legenda().text('Auditoria fora do ar nao derruba o pagamento que ja aconteceu.', 0.4),
    selo().opacity(0, 0.3),
  );

  const auditoria = servicos[2];
  yield* all(
    auditoria.rect().stroke(RED, 0.4),
    auditoria.rect().opacity(0.55, 0.4),
    falha().opacity(1, 0.4),
    barramentos[2]().stroke(RED, 0.4),
  );
  yield* waitFor(0.5);

  // Nova publicacao: os outros tres seguem reagindo normalmente.
  yield* all(
    ...pulsos
      .filter((_, i) => i !== 2)
      .map(pulso => all(pulso().end(1, 0.6), delay(0.3, pulso().start(1, 0.6)))),
    all(barramentoNota().stroke(GREEN, 0.4)),
  );
  yield* all(
    pedido().stroke(GREEN, 0.3),
    selo().text('pagamento concluido', 0),
    selo().opacity(1, 0.4),
  );
  yield* waitFor(2);
});
