import type { CategoriaVantagem, PoliticaBeneficio } from './api'

export const categoriasComprovante: Record<CategoriaVantagem, string> = {
  GERAL: 'Vantagem geral',
  RESTAURANTE: 'Desconto em restaurante',
  MENSALIDADE: 'Desconto em mensalidade',
  PRODUTO: 'Retirada de produto',
}

export const politicasBeneficio: Record<PoliticaBeneficio, string> = {
  CUSTO_FIXO: 'Custo fixo',
  DESCONTO_FIXO: 'Desconto fixo em moedas',
  PROGRESSIVO: 'Desconto progressivo por saldo',
}
