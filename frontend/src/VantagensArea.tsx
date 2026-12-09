import { useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'
import { mensagemErro, request } from './api'
import type {
  CategoriaVantagem,
  CotacaoResgate,
  Movimentacao,
  PoliticaBeneficio,
  Sessao,
  Vantagem,
} from './api'
import useOperacao from './useOperacao'
import { ConfirmarCupom, DadosCupom } from './Cupons'
import { categoriasComprovante, politicasBeneficio } from './catalogo'

const numeros = new Intl.NumberFormat('pt-BR')
const reais = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

interface PedidoResgate {
  vantagemId: string
  custoEsperado?: number
}

function resgateValido(valor: unknown): valor is PedidoResgate {
  return (
    typeof valor === 'object' &&
    valor !== null &&
    'vantagemId' in valor &&
    typeof valor.vantagemId === 'string' &&
    valor.vantagemId.length > 0 &&
    (!('custoEsperado' in valor) ||
      (typeof valor.custoEsperado === 'number' &&
        Number.isSafeInteger(valor.custoEsperado) &&
        valor.custoEsperado > 0))
  )
}

function CadastroVantagem({ onSuccess }: { onSuccess: () => void }) {
  const [busy, setBusy] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const [sucesso, setSucesso] = useState(false)
  const [categoria, setCategoria] = useState<CategoriaVantagem>('GERAL')
  const [unidade, setUnidade] = useState<'percentual' | 'reais'>('percentual')
  const [politica, setPolitica] = useState<PoliticaBeneficio>('CUSTO_FIXO')
  const enviando = useRef(false)

  async function salvar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (enviando.current) return
    const formulario = event.currentTarget
    const dados = new FormData(formulario)
    const foto = dados.get('foto')
    const custo = Number(dados.get('custo'))
    const descricao = String(dados.get('descricao')).trim()
    setErro(null)
    setSucesso(false)
    if (!descricao || !Number.isSafeInteger(custo) || custo <= 0) {
      setErro('Informe a descrição e um custo inteiro positivo em moedas.')
      return
    }
    if (politica === 'DESCONTO_FIXO' && Number(dados.get('descontoMoedas')) >= custo) {
      setErro('Informe um desconto em moedas menor que o custo base.')
      return
    }
    if (
      !(foto instanceof File) ||
      !['image/jpeg', 'image/png'].includes(foto.type) ||
      foto.size === 0 ||
      foto.size > 2 * 1024 * 1024
    ) {
      setErro('Selecione uma foto PNG ou JPEG de até 2 MB.')
      return
    }
    dados.set('descricao', descricao)
    enviando.current = true
    setBusy(true)
    try {
      await request<Vantagem>('/vantagens', { method: 'POST', body: dados })
      formulario.reset()
      setCategoria('GERAL')
      setUnidade('percentual')
      setPolitica('CUSTO_FIXO')
      setSucesso(true)
      onSuccess()
    } catch (e) {
      setErro(mensagemErro(e))
    } finally {
      enviando.current = false
      setBusy(false)
    }
  }

  return (
    <section className="panel" aria-labelledby="cadastro-vantagem-titulo">
      <h2 id="cadastro-vantagem-titulo">Cadastrar vantagem</h2>
      {erro && (
        <p className="notice error" role="alert">
          {erro}
        </p>
      )}
      {sucesso && (
        <p className="notice success" role="status">
          Vantagem cadastrada e disponível no catálogo.
        </p>
      )}
      <form onSubmit={salvar}>
        <fieldset disabled={busy}>
          <legend className="sr-only">Dados da vantagem</legend>
          <div className="form-grid">
            <label className="wide">
              Descrição
              <textarea name="descricao" rows={3} maxLength={2000} required />
            </label>
            <label>
              Custo base em moedas
              <input
                name="custo"
                type="number"
                min="1"
                max={Number.MAX_SAFE_INTEGER}
                step="1"
                inputMode="numeric"
                required
              />
            </label>
            <label>
              Foto da vantagem
              <input
                name="foto"
                type="file"
                accept="image/png,image/jpeg"
                required
                aria-describedby="foto-hint"
              />
              <small id="foto-hint">PNG ou JPEG, até 2 MB.</small>
            </label>
            <label>
              Categoria da vantagem
              <select
                name="categoria"
                value={categoria}
                onChange={(event) => {
                  setCategoria(event.target.value as CategoriaVantagem)
                  setUnidade('percentual')
                }}
              >
                {Object.entries(categoriasComprovante).map(([valor, rotulo]) => (
                  <option key={valor} value={valor}>
                    {rotulo}
                  </option>
                ))}
              </select>
            </label>
            {categoria === 'RESTAURANTE' && (
              <>
                <label>
                  Tipo de desconto no restaurante
                  <select
                    value={unidade}
                    onChange={(event) =>
                      setUnidade(event.target.value === 'reais' ? 'reais' : 'percentual')
                    }
                  >
                    <option value="percentual">Percentual</option>
                    <option value="reais">Valor em reais</option>
                  </select>
                </label>
                {unidade === 'percentual' && (
                  <label>
                    Desconto no restaurante (%)
                    <input
                      name="percentualBeneficio"
                      type="number"
                      min="1"
                      max="100"
                      step="1"
                      required
                    />
                  </label>
                )}
              </>
            )}
            {(categoria === 'MENSALIDADE' ||
              (categoria === 'RESTAURANTE' && unidade === 'reais')) && (
              <label>
                Valor do desconto (R$)
                <input
                  key={categoria}
                  name="valorBeneficio"
                  type="number"
                  min="0.01"
                  max="9999999999.99"
                  step="0.01"
                  required
                />
              </label>
            )}
            {categoria === 'PRODUTO' && (
              <label>
                Produto para retirada
                <input name="produto" maxLength={200} required />
              </label>
            )}
            {(categoria === 'PRODUTO' || categoria === 'RESTAURANTE') && (
              <label className="wide">
                {categoria === 'PRODUTO' ? 'Instruções de retirada' : 'Instruções de uso'}
                <textarea key={categoria} name="instrucoes" rows={2} maxLength={1000} required />
              </label>
            )}
            <label>
              Política de benefício
              <select
                name="politica"
                value={politica}
                onChange={(event) => setPolitica(event.target.value as PoliticaBeneficio)}
              >
                {Object.entries(politicasBeneficio).map(([valor, rotulo]) => (
                  <option key={valor} value={valor}>
                    {rotulo}
                  </option>
                ))}
              </select>
            </label>
            {politica === 'DESCONTO_FIXO' && (
              <label>
                Moedas descontadas do custo base
                <input
                  name="descontoMoedas"
                  type="number"
                  min="1"
                  max={Number.MAX_SAFE_INTEGER}
                  step="1"
                  required
                />
              </label>
            )}
            {politica === 'PROGRESSIVO' && (
              <>
                <label>
                  Moedas no saldo por faixa
                  <input
                    name="faixaSaldo"
                    type="number"
                    min="1"
                    max={Number.MAX_SAFE_INTEGER}
                    step="1"
                    required
                  />
                </label>
                <label>
                  Desconto por faixa (%)
                  <input
                    name="percentualPorFaixa"
                    type="number"
                    min="1"
                    max="100"
                    step="1"
                    required
                  />
                </label>
                <p className="hint wide">
                  O percentual aumenta a cada faixa completa no saldo. O custo mínimo é uma moeda.
                </p>
              </>
            )}
          </div>
          <div className="form-actions">
            <button className="button primary" type="submit">
              {busy ? 'Cadastrando…' : 'Cadastrar vantagem'}
            </button>
          </div>
        </fieldset>
      </form>
    </section>
  )
}

export default function VantagensArea({
  sessao,
  onResgate,
}: {
  sessao: Sessao
  onResgate: () => void
}) {
  const [vantagens, setVantagens] = useState<Vantagem[]>([])
  const [erro, setErro] = useState<string | null>(null)
  const [versao, setVersao] = useState(0)
  const [versaoCarregada, setVersaoCarregada] = useState(-1)
  const carregando = versaoCarregada !== versao
  const [selecionada, setSelecionada] = useState<Vantagem | null>(null)
  const [cotacao, setCotacao] = useState<CotacaoResgate | null>(null)
  const [erroCotacao, setErroCotacao] = useState<string | null>(null)
  const [versaoCotacao, setVersaoCotacao] = useState(0)
  const [cupom, setCupom] = useState<Movimentacao | null>(null)
  const confirmacao = useRef<HTMLHeadingElement>(null)
  const operacao = useOperacao(`resgate:${sessao.id}`, '/moedas/resgates', resgateValido)
  const empresa = sessao.perfil === 'EMPRESA'
  const vantagemPendente = vantagens.find((v) => v.id === operacao.pendente?.dados.vantagemId)
  const escolha = operacao.pendente ? vantagemPendente : selecionada
  const confirmarVisivel = !empresa && (!!operacao.pendente || !!selecionada)
  const selecionadaId = selecionada?.id
  const custoConfirmacao = operacao.pendente
    ? operacao.pendente.dados.custoEsperado
    : cotacao?.custo

  useEffect(() => {
    const abort = new AbortController()
    request<Vantagem[]>('/vantagens', { signal: abort.signal })
      .then((lista) => {
        if (!abort.signal.aborted) {
          setVantagens(lista)
          setErro(null)
        }
      })
      .catch((e) => {
        if (!abort.signal.aborted) setErro(mensagemErro(e))
      })
      .finally(() => {
        if (!abort.signal.aborted) setVersaoCarregada(versao)
      })
    return () => abort.abort()
  }, [versao])
  useEffect(() => {
    if (!selecionadaId) return
    const abort = new AbortController()
    request<CotacaoResgate>(`/vantagens/${selecionadaId}/cotacao`, { signal: abort.signal })
      .then((dados) => {
        if (abort.signal.aborted) return
        if (Number.isSafeInteger(dados.custo)) setCotacao(dados)
        else setErroCotacao('O custo ultrapassa o limite que pode ser exibido no navegador.')
      })
      .catch((e) => {
        if (!abort.signal.aborted) setErroCotacao(mensagemErro(e))
      })
    return () => abort.abort()
  }, [selecionadaId, versaoCotacao])
  useEffect(() => {
    if (confirmarVisivel) confirmacao.current?.focus()
  }, [confirmarVisivel, selecionada?.id])

  function atualizarCotacao() {
    setCotacao(null)
    setErroCotacao(null)
    setVersaoCotacao((versao) => versao + 1)
  }

  async function resgatar() {
    const pedido =
      operacao.pendente?.dados ??
      (selecionada && cotacao?.saldoSuficiente
        ? { vantagemId: selecionada.id, custoEsperado: cotacao.custo }
        : null)
    if (!pedido) return
    setCupom(null)
    const resultado = await operacao.executar(pedido)
    if (resultado) {
      setCupom(resultado)
      setSelecionada(null)
      onResgate()
    } else {
      if (!selecionada && vantagemPendente) setSelecionada(vantagemPendente)
      atualizarCotacao()
    }
  }

  return (
    <div className="activity-stack">
      {empresa && <CadastroVantagem onSuccess={() => setVersao((v) => v + 1)} />}
      {empresa && <ConfirmarCupom />}
      <div className="section-heading">
        <h2>{empresa ? 'Minhas vantagens' : 'Vantagens para você'}</h2>
        <button
          className="button secondary small-button"
          disabled={carregando}
          onClick={() => setVersao((v) => v + 1)}
        >
          Atualizar vantagens
        </button>
      </div>
      {erro && (
        <p className="notice error" role="alert">
          {erro}
        </p>
      )}
      {operacao.erro && (
        <p className="notice error" role="alert">
          {operacao.erro}
        </p>
      )}
      {cupom && (
        <section className="notice success coupon-result" role="status">
          <h2>Resgate registrado</h2>
          <p>{numeros.format(cupom.quantidade)} moedas debitadas no resgate original.</p>
          {cupom.cupomCodigo && <DadosCupom codigo={cupom.cupomCodigo} situacao={cupom.resgate} />}
          <p>Consulte o saldo e o extrato para acompanhar o resgate.</p>
        </section>
      )}
      {confirmarVisivel && (
        <section className="panel redemption-panel" aria-labelledby="confirmar-resgate-titulo">
          <h2 id="confirmar-resgate-titulo" tabIndex={-1} ref={confirmacao}>
            {operacao.pendente ? 'Confirmar resgate pendente' : 'Confirmar resgate'}
          </h2>
          {escolha ? (
            <>
              <p>{escolha.descricao}</p>
              <p>
                {escolha.empresa}
                {custoConfirmacao !== undefined && (
                  <>
                    {' '}
                    · <strong>{numeros.format(custoConfirmacao)} moedas</strong>
                  </>
                )}
              </p>
            </>
          ) : (
            <p>
              Vantagem selecionada anteriormente. Confirme novamente para consultar o resultado da
              operação.
            </p>
          )}
          {!operacao.pendente && (
            <>
              {erroCotacao ? (
                <p className="notice error" role="alert">
                  {erroCotacao}
                </p>
              ) : !cotacao ? (
                <p className="hint" role="status">
                  Calculando custo do resgate…
                </p>
              ) : (
                !cotacao.saldoSuficiente && (
                  <p className="hint" role="status">
                    Saldo insuficiente para este custo.
                  </p>
                )
              )}
              {(erroCotacao || (cotacao && !cotacao.saldoSuficiente)) && (
                <button
                  type="button"
                  className="button secondary small-button"
                  onClick={atualizarCotacao}
                >
                  Atualizar custo
                </button>
              )}
            </>
          )}
          <p className="hint">
            O custo será descontado do seu saldo. Você receberá um código para apresentar na
            empresa.
          </p>
          {operacao.pendente && (
            <p className="hint">A mesma identificação será usada para evitar um segundo débito.</p>
          )}
          <div className="form-actions">
            <button
              className="button primary"
              disabled={operacao.busy || (!operacao.pendente && !cotacao?.saldoSuficiente)}
              onClick={() => void resgatar()}
            >
              {operacao.busy
                ? 'Confirmando…'
                : operacao.pendente
                  ? 'Confirmar novamente'
                  : 'Confirmar troca de moedas'}
            </button>
            {!operacao.pendente && (
              <button
                className="button text-button"
                disabled={operacao.busy}
                onClick={() => setSelecionada(null)}
              >
                Cancelar
              </button>
            )}
          </div>
        </section>
      )}
      {carregando ? (
        <p className="hint" role="status">
          Carregando vantagens…
        </p>
      ) : vantagens.length === 0 && !erro ? (
        <p className="empty-state">
          {empresa
            ? 'Sua empresa ainda não cadastrou vantagens.'
            : 'Ainda não há vantagens disponíveis. Volte em breve.'}
        </p>
      ) : null}
      <div className="advantages-grid">
        {vantagens.map((vantagem) => (
          <article className="advantage-card" key={vantagem.id}>
            <img src={vantagem.fotoUrl} alt={`Foto: ${vantagem.descricao}`} loading="lazy" />
            <div className="advantage-body">
              <p className="advantage-company">{vantagem.empresa}</p>
              <h3>{vantagem.descricao}</h3>
              {vantagem.categoria !== 'GERAL' && <p>{categoriasComprovante[vantagem.categoria]}</p>}
              {vantagem.produto && <p>Produto para retirada: {vantagem.produto}</p>}
              {vantagem.percentualBeneficio !== null && (
                <p>Desconto: {vantagem.percentualBeneficio}%</p>
              )}
              {vantagem.valorBeneficio !== null && (
                <p>Desconto: {reais.format(vantagem.valorBeneficio)}</p>
              )}
              <strong className="advantage-price">
                {numeros.format(vantagem.custo)}{' '}
                <span>moedas{vantagem.politica !== 'CUSTO_FIXO' ? ' de custo base' : ''}</span>
              </strong>
              {vantagem.politica === 'DESCONTO_FIXO' && vantagem.descontoMoedas !== null && (
                <p>Desconto de {numeros.format(vantagem.descontoMoedas)} moedas no resgate.</p>
              )}
              {vantagem.politica === 'PROGRESSIVO' && vantagem.faixaSaldo !== null && (
                <p>
                  {vantagem.percentualPorFaixa}% de desconto a cada{' '}
                  {numeros.format(vantagem.faixaSaldo)} moedas no saldo.
                </p>
              )}
              {!empresa && (
                <button
                  className="button secondary"
                  disabled={operacao.busy || !!operacao.pendente}
                  onClick={() => {
                    setSelecionada(vantagem)
                    setCupom(null)
                    atualizarCotacao()
                  }}
                >
                  Selecionar vantagem<span className="sr-only">: {vantagem.descricao}</span>
                </button>
              )}
            </div>
          </article>
        ))}
      </div>
    </div>
  )
}
