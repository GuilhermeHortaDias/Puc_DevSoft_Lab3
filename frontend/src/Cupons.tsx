import { useRef, useState } from 'react'
import type { FormEvent } from 'react'
import { json, mensagemErro, request } from './api'
import type { ResgateSituacao } from './api'
import { categoriasComprovante } from './catalogo'

const datas = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
const estados: Record<ResgateSituacao['estado'], string> = {
  SOLICITADO: 'Solicitado, aguardando envio do email',
  AGUARDANDO_UTILIZACAO: 'Aguardando utilização',
  CONFIRMADO: 'Utilização confirmada',
  CANCELADO: 'Cancelado',
  EXPIRADO: 'Expirado',
}

export function DadosCupom({
  codigo,
  situacao,
}: {
  codigo: string
  situacao: ResgateSituacao | null
}) {
  return (
    <>
      <p>
        {situacao ? categoriasComprovante[situacao.categoriaComprovante] : 'Cupom'}{' '}
        <code className="coupon-code">{codigo}</code>
      </p>
      {situacao ? (
        <p>
          {estados[situacao.estado]}
          {situacao.estado === 'AGUARDANDO_UTILIZACAO' && situacao.expiraEm && (
            <>
              {' '}
              · Válido até{' '}
              <time dateTime={situacao.expiraEm}>{datas.format(new Date(situacao.expiraEm))}</time>
            </>
          )}
        </p>
      ) : (
        <p>Apresente o código na empresa para a troca presencial.</p>
      )}
    </>
  )
}

export function ConfirmarCupom() {
  const [ocupado, setOcupado] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const [confirmado, setConfirmado] = useState(false)
  const enviando = useRef(false)

  async function confirmar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (enviando.current) return
    const formulario = event.currentTarget
    const codigo = String(new FormData(formulario).get('codigo') ?? '').trim()
    setErro(null)
    setConfirmado(false)
    if (!codigo) {
      setErro('Informe o código do cupom.')
      return
    }

    enviando.current = true
    setOcupado(true)
    try {
      await request<ResgateSituacao>('/moedas/resgates/confirmacoes', json('POST', { codigo }))
      formulario.reset()
      setConfirmado(true)
    } catch (falha) {
      setErro(mensagemErro(falha))
    } finally {
      enviando.current = false
      setOcupado(false)
    }
  }

  return (
    <section className="panel" aria-labelledby="confirmar-cupom-titulo">
      <h2 id="confirmar-cupom-titulo">Confirmar utilização de cupom</h2>
      {erro && (
        <p className="notice error" role="alert">
          {erro}
        </p>
      )}
      {confirmado && (
        <p className="notice success" role="status">
          Utilização do cupom confirmada.
        </p>
      )}
      <form onSubmit={confirmar}>
        <fieldset disabled={ocupado}>
          <div className="form-grid">
            <label>
              Código do cupom
              <input name="codigo" maxLength={40} autoComplete="off" required />
            </label>
          </div>
          <div className="form-actions">
            <button type="submit" className="button primary">
              {ocupado ? 'Confirmando…' : 'Confirmar utilização'}
            </button>
          </div>
        </fieldset>
      </form>
    </section>
  )
}
