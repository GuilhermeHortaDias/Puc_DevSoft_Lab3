import { cp, mkdir, rm, writeFile } from 'node:fs/promises'

let backend
try {
  backend = new URL(process.env.BACKEND_ORIGIN ?? '')
} catch {
  throw new Error('Defina BACKEND_ORIGIN com a origem HTTPS da API publicada no Render.')
}
if (
  backend.protocol !== 'https:' ||
  backend.username ||
  backend.password ||
  backend.pathname !== '/' ||
  backend.search ||
  backend.hash
) {
  throw new Error('BACKEND_ORIGIN deve conter somente https://host, sem credenciais ou caminhos.')
}

const raiz = new URL('../', import.meta.url)
const saida = new URL('.vercel/output/', raiz)
await rm(saida, { recursive: true, force: true })
await mkdir(saida, { recursive: true })
await cp(new URL('dist/', raiz), new URL('static/', saida), { recursive: true })

const semCache = {
  'Cache-Control': 'private, no-store, max-age=0',
  'CDN-Cache-Control': 'no-store',
  'Vercel-CDN-Cache-Control': 'no-store',
}
const configuracao = {
  version: 3,
  routes: [
    // A API é encaminhada antes dos arquivos e nunca recebe o HTML da aplicação.
    { src: '^/api$', dest: `${backend.origin}/api`, headers: semCache },
    { src: '^/api/(.*)$', dest: `${backend.origin}/api/$1`, headers: semCache },
    { handle: 'filesystem' },
    { src: '^/.*$', dest: '/index.html' },
  ],
}
await writeFile(new URL('config.json', saida), JSON.stringify(configuracao, null, 2) + '\n')
console.log('Artefato Vercel preparado em .vercel/output; /api usa o proxy HTTPS sem cache.')
