import fs from 'fs';
import path from 'path';
import {Plugin, defineConfig} from 'vite';
import motionCanvas from '@motion-canvas/vite-plugin';
import ffmpeg from '@motion-canvas/ffmpeg';

const SRC = path.resolve(__dirname, 'src');

/**
 * Cada apresentacao e uma pasta em `src/` com um `project.ts` dentro.
 * Basta criar `src/factory/project.ts` para a apresentacao aparecer aqui.
 */
function descobrirApresentacoes(): string[] {
  return fs
    .readdirSync(SRC, {withFileTypes: true})
    .filter(
      entrada =>
        entrada.isDirectory() &&
        fs.existsSync(path.join(SRC, entrada.name, 'project.ts')),
    )
    .map(entrada => entrada.name)
    .sort();
}

/**
 * O editor do Motion Canvas deriva a rota do caminho do arquivo de projeto,
 * entao `src/observer/project.ts` seria servido em `/src/observer/project`.
 * Este middleware reescreve `/observer` para essa rota antes do plugin do
 * editor ver a requisicao, deixando cada apresentacao no seu proprio nome.
 */
function rotasCurtas(apresentacoes: string[]): Plugin {
  const destinos = new Map(
    apresentacoes.map(nome => [`/${nome}`, `/src/${nome}/project`]),
  );

  return {
    name: 'apresentacoes:rotas-curtas',
    enforce: 'pre',
    configureServer(server) {
      server.middlewares.use((req, _res, next) => {
        if (req.url) {
          const [caminho, query] = req.url.split('?');
          const destino = destinos.get(caminho.replace(/\/$/, ''));
          if (destino) {
            req.url = query ? `${destino}?${query}` : destino;
          }
        }
        next();
      });
    },
  };
}

const apresentacoes = descobrirApresentacoes();

export default defineConfig({
  plugins: [
    rotasCurtas(apresentacoes),
    motionCanvas({
      project: apresentacoes.map(nome => `./src/${nome}/project.ts`),
    }),
    ffmpeg(),
  ],
});
