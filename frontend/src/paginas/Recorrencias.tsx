import { useState } from 'react'
import { api } from '../api'
import { Aviso, Campo, EscolhaTipo, JanelaFormulario, NomeCategoria, OpcoesCategoria, Valor } from '../componentes/basicos'
import { idDoFormulario, ouNulo, valorDoFormulario } from '../componentes/valorFormulario'
import { dataBR, hojeISO, valorParaCampo } from '../formato'
import type { Categoria, Frequencia, Recorrencia, Tipo } from '../tipos'
import { useDados } from '../useDados'

const FREQUENCIAS: Record<Frequencia, string> = { SEMANAL: 'Toda semana', MENSAL: 'Todo mês', ANUAL: 'Todo ano' }

const situacao = (r: Recorrencia) =>
  !r.ativa ? 'Pausada' : r.proximoVencimento ? `Próximo lançamento em ${dataBR(r.proximoVencimento)}` : 'Encerrada'

export function Recorrencias() {
  const [editando, setEditando] = useState<Recorrencia | 'nova'>()
  const [erroAcao, setErroAcao] = useState<string>()
  const { dados: categorias = [] } = useDados('categorias', () => api.buscar<Categoria[]>('/categorias'))
  const { dados: lista, erro, recarregar } = useDados('recorrencias', () => api.buscar<Recorrencia[]>('/recorrencias'))

  async function agir(acao: () => Promise<unknown>) {
    setErroAcao(undefined)
    try { await acao(); recarregar() } catch (e) { setErroAcao((e as Error).message) }
  }
  const alternar = (r: Recorrencia) => agir(() => api.alterar(`/recorrencias/${r.id}`,
    { categoriaId: r.categoria.id, descricao: r.descricao, valor: r.valor, fim: r.fim, ativa: !r.ativa }))
  const apagar = (r: Recorrencia) => {
    if (confirm(`Apagar a recorrência "${r.descricao}"? O que já foi lançado continua no histórico.`)) agir(() => api.remover(`/recorrencias/${r.id}`))
  }

  return (
    <>
      <div className="cabecalho"><h1>Recorrências</h1><button onClick={() => setEditando('nova')}>Nova recorrência</button></div>
      <Aviso>{erro ?? erroAcao}</Aviso>
      {lista?.length === 0 && <p className="vazio">Cadastre aluguel, assinaturas e salário uma vez. Cada vencimento vira uma movimentação sozinho.</p>}
      {!!lista?.length && (
        <section><ul className="lista">{lista.map((r) => (
          <li key={r.id} className={r.ativa ? undefined : 'apagado'}>
            <div className="principal"><strong>{r.descricao}</strong><span><NomeCategoria categoria={r.categoria} /></span></div>
            <div className="prazo">{FREQUENCIAS[r.frequencia]}<small>{situacao(r)}</small></div>
            <Valor tipo={r.tipo} valor={r.valor} />
            <div className="acoes">
              <button className="discreto" aria-label={`Editar ${r.descricao}`} onClick={() => setEditando(r)}>Editar</button>
              <button className="discreto" aria-label={`${r.ativa ? 'Pausar' : 'Retomar'} ${r.descricao}`} onClick={() => alternar(r)}>{r.ativa ? 'Pausar' : 'Retomar'}</button>
              <button className="discreto" aria-label={`Apagar ${r.descricao}`} onClick={() => apagar(r)}>Apagar</button>
            </div>
          </li>
        ))}</ul></section>
      )}
      {editando && <Formulario atual={editando === 'nova' ? undefined : editando} categorias={categorias} aoFechar={() => setEditando(undefined)} aoSalvar={recarregar} />}
    </>
  )
}

function Formulario({ atual, categorias, aoFechar, aoSalvar }: { atual?: Recorrencia; categorias: Categoria[]; aoFechar: () => void; aoSalvar: () => void }) {
  const [tipo, setTipo] = useState<Tipo>(atual?.tipo ?? 'DESPESA')
  async function salvar(dados: FormData) {
    const comum = { categoriaId: idDoFormulario(dados), descricao: dados.get('descricao'), valor: valorDoFormulario(dados), fim: ouNulo(dados.get('fim')) }
    if (atual) await api.alterar(`/recorrencias/${atual.id}`, { ...comum, ativa: atual.ativa })
    else await api.criar('/recorrencias', { ...comum, tipo, frequencia: dados.get('frequencia'), inicio: ouNulo(dados.get('inicio')) })
    aoSalvar()
  }
  return (
    <JanelaFormulario titulo={atual ? 'Editar recorrência' : 'Nova recorrência'} acao="Salvar recorrência" aoFechar={aoFechar} aoSalvar={salvar}>
      {(erros) => (
        <>
          {atual ? <p className="suave">As mudanças valem para os próximos lançamentos.</p> : <EscolhaTipo tipo={tipo} aoMudar={setTipo} />}
          <Campo rotulo="Valor (R$)" erro={erros.valor}><input name="valor" inputMode="decimal" placeholder="0,00" autoFocus defaultValue={atual && valorParaCampo(atual.valor)} /></Campo>
          <Campo rotulo="Descrição" erro={erros.descricao}><input name="descricao" maxLength={120} defaultValue={atual?.descricao} /></Campo>
          <Campo rotulo="Categoria" erro={erros.categoriaId}>
            <select key={`${tipo}-${categorias.length}`} name="categoriaId" defaultValue={atual?.categoria.id ?? ''}>
              <option value="">Escolha</option><OpcoesCategoria categorias={categorias} tipo={tipo} atual={atual?.categoria.id} />
            </select>
          </Campo>
          {!atual && (
            <>
              <Campo rotulo="Repete" erro={erros.frequencia}>
                <select name="frequencia" defaultValue="MENSAL">{Object.entries(FREQUENCIAS).map(([v, nome]) => <option key={v} value={v}>{nome}</option>)}</select>
              </Campo>
              <Campo rotulo="Primeiro vencimento" erro={erros.inicio} ajuda="Se já passou, os lançamentos até hoje são criados agora."><input name="inicio" type="date" defaultValue={hojeISO()} /></Campo>
            </>
          )}
          <Campo rotulo="Termina em (opcional)" erro={erros.fim}><input name="fim" type="date" defaultValue={atual?.fim ?? ''} /></Campo>
        </>
      )}
    </JanelaFormulario>
  )
}
