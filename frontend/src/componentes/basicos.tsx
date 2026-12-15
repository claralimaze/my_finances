import { type FormEvent, type ReactNode, useEffect, useRef, useState } from 'react'
import { ErroApi } from '../api'
import { mesAtual, moeda, nomeMes, somarMeses } from '../formato'
import type { Categoria, Tipo } from '../tipos'

export function Campo({ rotulo, erro, ajuda, children }: { rotulo: string; erro?: string; ajuda?: string; children: ReactNode }) {
  return (
    <label className="campo">
      <span>{rotulo}</span>
      {children}
      {ajuda && !erro && <small>{ajuda}</small>}
      {erro && <small className="erro" role="alert">{erro}</small>}
    </label>
  )
}

export function Aviso({ children }: { children?: ReactNode }) {
  return children ? <p className="aviso" role="alert">{children}</p> : null
}

export function SeletorMes({ mes, aoMudar }: { mes: string; aoMudar: (mes: string) => void }) {
  return (
    <div className="seletor-mes">
      <button className="discreto" aria-label="Mês anterior" onClick={() => aoMudar(somarMeses(mes, -1))}>‹</button>
      <h1 aria-live="polite">{nomeMes(mes)}</h1>
      <button className="discreto" aria-label="Próximo mês" onClick={() => aoMudar(somarMeses(mes, 1))}>›</button>
      {mes !== mesAtual() && <button className="discreto" onClick={() => aoMudar(mesAtual())}>Voltar ao mês atual</button>}
    </div>
  )
}

export function Valor({ tipo, valor }: { tipo: Tipo; valor: number }) {
  return <span className="valor">{tipo === 'DESPESA' ? '−' : '+'} {moeda(valor)}</span>
}

export function NomeCategoria({ categoria }: { categoria: Pick<Categoria, 'nome' | 'cor'> }) {
  return <span className="categoria"><i style={{ background: categoria.cor }} />{categoria.nome}</span>
}

/** Opções ativas do tipo pedido, mais a que já estava escolhida, mesmo que arquivada. */
export function OpcoesCategoria({ categorias, tipo, atual }: { categorias: Categoria[]; tipo?: Tipo; atual?: number }) {
  return categorias
    .filter((c) => (!tipo || c.tipo === tipo) && (!c.arquivada || c.id === atual))
    .map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)
}

interface FormularioProps {
  titulo: string
  acao: string
  aoFechar: () => void
  aoSalvar: (dados: FormData) => Promise<void>
  children: (erros: Record<string, string>) => ReactNode
}

/** Janela com formulário: cuida do envio, dos erros por campo e do bloqueio de clique duplo. */
export function JanelaFormulario({ titulo, acao, aoFechar, aoSalvar, children }: FormularioProps) {
  const janela = useRef<HTMLDialogElement>(null)
  const [erro, setErro] = useState<ErroApi>()
  const [enviando, setEnviando] = useState(false)

  useEffect(() => { if (!janela.current?.open) janela.current?.showModal() }, [])

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setEnviando(true)
    setErro(undefined)
    try {
      await aoSalvar(new FormData(evento.currentTarget))
      aoFechar()
    } catch (e) {
      setErro(e instanceof ErroApi ? e : new ErroApi('Não foi possível salvar. Tente de novo.'))
      setEnviando(false)
    }
  }

  return (
    <dialog ref={janela} onClose={aoFechar} aria-label={titulo}>
      <form onSubmit={enviar} noValidate>
        <h2>{titulo}</h2>
        <Aviso>{erro?.message}</Aviso>
        {children(erro?.campos ?? {})}
        <div className="acoes">
          <button type="button" className="secundario" onClick={aoFechar}>Cancelar</button>
          <button disabled={enviando}>{enviando ? 'Salvando…' : acao}</button>
        </div>
      </form>
    </dialog>
  )
}

export function EscolhaTipo({ tipo, aoMudar }: { tipo: Tipo; aoMudar: (tipo: Tipo) => void }) {
  return (
    <fieldset className="escolha">
      <legend>Tipo</legend>
      {(['DESPESA', 'RECEITA'] as const).map((t) => (
        <label key={t}><input type="radio" name="tipo" checked={tipo === t} onChange={() => aoMudar(t)} />{t === 'DESPESA' ? 'Despesa' : 'Receita'}</label>
      ))}
    </fieldset>
  )
}
