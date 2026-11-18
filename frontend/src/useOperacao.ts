import { useRef, useState } from 'react'
import { ApiError, json, mensagemErro, request } from './api'
import type { Movimentacao } from './api'

interface Tentativa<T> {
  requisicaoId: string
  dados: T
}

export default function useOperacao<T extends object>(
  chave: string,
  caminho: string,
  validarDados: (valor: unknown) => valor is T,
) {
  const storageKey = `moeda-estudantil:operacao:v1:${chave}`
  const [pendente, setPendente] = useState<Tentativa<T> | null>(() => {
    try {
      const valor: unknown = JSON.parse(sessionStorage.getItem(storageKey) ?? 'null')
      if (
        typeof valor === 'object' &&
        valor !== null &&
        'requisicaoId' in valor &&
        typeof valor.requisicaoId === 'string' &&
        /^[0-9a-f]{8}-([0-9a-f]{4}-){3}[0-9a-f]{12}$/i.test(valor.requisicaoId) &&
        'dados' in valor &&
        validarDados(valor.dados)
      ) {
        return { requisicaoId: valor.requisicaoId, dados: valor.dados }
      }
      return null
    } catch {
      return null
    }
  })
  const [busy, setBusy] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const enviando = useRef(false)

  function limparPendente() {
    // A falha de limpeza não muda uma resposta já confirmada pelo servidor.
    // Se o registro reaparecer ao recarregar, seu UUID continua idempotente.
    try {
      sessionStorage.removeItem(storageKey)
    } catch {
      // Armazenamento pode ter sido bloqueado depois de iniciar o pedido.
    }
    setPendente(null)
  }

  async function executar(dados?: T): Promise<Movimentacao | null> {
    if (enviando.current || (!pendente && !dados)) return null
    const tentativa = pendente ?? (dados && { requisicaoId: crypto.randomUUID(), dados })
    if (!tentativa) return null
    try {
      // Só enviar após guardar a identificação para uma eventual recarga da página.
      sessionStorage.setItem(storageKey, JSON.stringify(tentativa))
    } catch {
      setErro('Habilite o armazenamento do navegador para confirmar esta operação com segurança.')
      return null
    }
    enviando.current = true
    setBusy(true)
    setErro(null)
    setPendente(tentativa)
    try {
      const resultado = await request<Movimentacao | undefined>(caminho, {
        ...json('POST', { ...tentativa.dados, requisicaoId: tentativa.requisicaoId }),
        signal: AbortSignal.timeout(20_000),
      })
      if (!resultado?.id) throw new Error('Resposta sem confirmação da movimentação.')
      limparPendente()
      return resultado
    } catch (e) {
      const definitivo =
        e instanceof ApiError &&
        e.status >= 400 &&
        e.status < 500 &&
        ![401, 403, 408, 429].includes(e.status)
      if (definitivo) {
        limparPendente()
      }
      setErro(
        `${mensagemErro(e)}${definitivo ? '' : ' Tente confirmar novamente: a mesma identificação será usada para evitar duplicidade.'}`,
      )
      return null
    } finally {
      enviando.current = false
      setBusy(false)
    }
  }

  return { pendente, busy, erro, executar }
}
