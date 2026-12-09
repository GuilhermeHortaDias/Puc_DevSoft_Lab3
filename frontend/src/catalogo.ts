import type { CategoriaVantagem } from './api'

export const categoriasComprovante: Record<CategoriaVantagem, string> = {
  GERAL: 'Vantagem geral',
  RESTAURANTE: 'Desconto em restaurante',
  MENSALIDADE: 'Desconto em mensalidade',
  PRODUTO: 'Retirada de produto',
}
