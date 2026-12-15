import { useState } from 'react'
import { api } from '../api'
import { Aviso, Campo, EscolhaTipo, JanelaFormulario, NomeCategoria } from '../componentes/basicos'
import type { Categoria, Tipo } from '../tipos'
import { useDados } from '../useDados'

const CORES = { Azul: '#257de0', Laranja: '#f47230', Turquesa: '#00b894', Amarelo: '#f2a600', Rosa: '#ee7fac', Verde: '#008a17', Violeta: '#6a4ce2', Vermelho: '#ec4647' }

export function Categorias() {
  const [editando, setEditando] = useState<Categoria | 'nova'>()
  const [erroAcao, setErroAcao] = useState<string>()
  const { dados: lista = [], erro, recarregar } = useDados('categorias', () => api.buscar<Categoria[]>('/categorias'))

  async function agir(acao: () => Promise<unknown>) {
    setErroAcao(undefined)
    try { await acao(); recarregar() } catch (e) { setErroAcao((e as Error).message) }
  }
  const remover = (c: Categoria) => {
    if (confirm(`Remover "${c.nome}"? Se já foi usada, ela é arquivada e o histórico continua igual.`)) agir(() => api.remover(`/categorias/${c.id}`))
  }

  return (
    <>
      <div className="cabecalho"><h1>Categorias</h1><button onClick={() => setEditando('nova')}>Nova categoria</button></div>
      <Aviso>{erro ?? erroAcao}</Aviso>
      <div className="duas">
        {(['DESPESA', 'RECEITA'] as const).map((tipo) => (
          <section key={tipo}>
            <h2>{tipo === 'DESPESA' ? 'Despesas' : 'Receitas'}</h2>
            <ul className="lista">{lista.filter((c) => c.tipo === tipo).map((c) => (
              <li key={c.id} className={c.arquivada ? 'apagado' : undefined}>
                <div className="principal"><NomeCategoria categoria={c} />{c.arquivada && <small>Arquivada</small>}</div>
                <div className="acoes">{c.arquivada
                  ? <button className="discreto" aria-label={`Restaurar ${c.nome}`} onClick={() => agir(() => api.criar(`/categorias/${c.id}/restaurar`))}>Restaurar</button>
                  : <><button className="discreto" aria-label={`Editar ${c.nome}`} onClick={() => setEditando(c)}>Editar</button><button className="discreto" aria-label={`Remover ${c.nome}`} onClick={() => remover(c)}>Remover</button></>}</div>
              </li>
            ))}</ul>
          </section>
        ))}
      </div>
      {editando && <Formulario atual={editando === 'nova' ? undefined : editando} aoFechar={() => setEditando(undefined)} aoSalvar={recarregar} />}
    </>
  )
}

function Formulario({ atual, aoFechar, aoSalvar }: { atual?: Categoria; aoFechar: () => void; aoSalvar: () => void }) {
  const [tipo, setTipo] = useState<Tipo>(atual?.tipo ?? 'DESPESA')
  async function salvar(dados: FormData) {
    const corpo = { nome: dados.get('nome'), tipo, cor: dados.get('cor') }
    if (atual) await api.alterar(`/categorias/${atual.id}`, corpo)
    else await api.criar('/categorias', corpo)
    aoSalvar()
  }
  return (
    <JanelaFormulario titulo={atual ? 'Editar categoria' : 'Nova categoria'} acao="Salvar categoria" aoFechar={aoFechar} aoSalvar={salvar}>
      {(erros) => (
        <>
          {!atual && <EscolhaTipo tipo={tipo} aoMudar={setTipo} />}
          <Campo rotulo="Nome" erro={erros.nome}><input name="nome" maxLength={60} autoFocus defaultValue={atual?.nome} /></Campo>
          <fieldset className="cores"><legend>Cor</legend>
            {Object.entries(CORES).map(([nome, cor]) => <input key={cor} type="radio" name="cor" value={cor} aria-label={nome} title={nome} style={{ background: cor }} defaultChecked={cor === (atual?.cor ?? CORES.Azul)} />)}
          </fieldset>
        </>
      )}
    </JanelaFormulario>
  )
}
