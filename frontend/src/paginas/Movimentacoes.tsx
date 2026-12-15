import { useState } from 'react'
import { api } from '../api'
import { Aviso, Campo, EscolhaTipo, JanelaFormulario, NomeCategoria, OpcoesCategoria, Valor } from '../componentes/basicos'
import { idDoFormulario, valorDoFormulario } from '../componentes/valorFormulario'
import { dataBR, hojeISO, limitesDoMes, mesAtual, moeda, valorParaCampo } from '../formato'
import type { Categoria, Extrato, Movimentacao, Tipo } from '../tipos'
import { useDados } from '../useDados'

const filtroInicial = () => ({ ...limitesDoMes(mesAtual()), tipo: '', categoriaId: '', busca: '' })

export function Movimentacoes() {
  const [filtro, setFiltro] = useState(filtroInicial)
  const [pagina, setPagina] = useState(0)
  const [editando, setEditando] = useState<Movimentacao | 'nova'>()
  const [erroAcao, setErroAcao] = useState<string>()
  const { dados: categorias = [] } = useDados('categorias', () => api.buscar<Categoria[]>('/categorias'))
  const { dados: extrato, erro, recarregar } = useDados(JSON.stringify([filtro, pagina]),
    () => api.buscar<Extrato>('/movimentacoes', { ...filtro, pagina }))

  const filtrar = (mudanca: Partial<typeof filtro>) => { setFiltro({ ...filtro, ...mudanca }); setPagina(0) }

  async function apagar(m: Movimentacao) {
    if (!confirm(`Apagar "${m.descricao}" de ${moeda(m.valor)}?`)) return
    setErroAcao(undefined)
    try {
      await api.remover(`/movimentacoes/${m.id}`)
      if (extrato?.itens.length === 1 && pagina > 0) setPagina(pagina - 1)
      else recarregar()
    } catch (e) { setErroAcao((e as Error).message) }
  }

  return (
    <>
      <div className="cabecalho"><h1>Movimentações</h1><button onClick={() => setEditando('nova')}>Nova movimentação</button></div>
      <div className="filtros">
        <Campo rotulo="De"><input type="date" value={filtro.inicio} onChange={(e) => filtrar({ inicio: e.target.value })} /></Campo>
        <Campo rotulo="Até"><input type="date" value={filtro.fim} onChange={(e) => filtrar({ fim: e.target.value })} /></Campo>
        <Campo rotulo="Tipo">
          <select value={filtro.tipo} onChange={(e) => filtrar({ tipo: e.target.value, categoriaId: '' })}>
            <option value="">Todos</option><option value="DESPESA">Despesas</option><option value="RECEITA">Receitas</option>
          </select>
        </Campo>
        <Campo rotulo="Categoria">
          <select value={filtro.categoriaId} onChange={(e) => filtrar({ categoriaId: e.target.value })}>
            <option value="">Todas</option>
            {categorias.filter((c) => !filtro.tipo || c.tipo === filtro.tipo).map((c) => <option key={c.id} value={c.id}>{c.nome}{c.arquivada && ' (arquivada)'}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Descrição"><input type="search" value={filtro.busca} onChange={(e) => filtrar({ busca: e.target.value })} /></Campo>
      </div>
      <Aviso>{erro ?? erroAcao}</Aviso>
      {extrato && (
        <section>
          <p className="totais">
            <span>{extrato.totalItens} {extrato.totalItens === 1 ? 'movimentação' : 'movimentações'}</span>
            <span>Receitas <strong>{moeda(extrato.receitas)}</strong></span>
            <span>Despesas <strong>{moeda(extrato.despesas)}</strong></span>
            <span>Saldo <strong>{moeda(extrato.saldo)}</strong></span>
          </p>
          {extrato.itens.length === 0 ? <p className="vazio">Nenhuma movimentação com estes filtros. Amplie o período ou registre uma nova.</p> : (
            <ul className="lista">{extrato.itens.map((m) => (
              <li key={m.id}>
                <time dateTime={m.data}>{dataBR(m.data)}</time>
                <div className="principal"><strong>{m.descricao}</strong><span><NomeCategoria categoria={m.categoria} />{m.recorrente && <span className="etiqueta">Recorrente</span>}</span></div>
                <Valor tipo={m.tipo} valor={m.valor} />
                <div className="acoes">
                  <button className="discreto" aria-label={`Editar ${m.descricao}`} onClick={() => setEditando(m)}>Editar</button>
                  <button className="discreto" aria-label={`Apagar ${m.descricao}`} onClick={() => apagar(m)}>Apagar</button>
                </div>
              </li>
            ))}</ul>
          )}
          {extrato.totalPaginas > 1 && (
            <div className="paginas">
              <button className="secundario" disabled={pagina === 0} onClick={() => setPagina(pagina - 1)}>Anterior</button>
              <span>Página {pagina + 1} de {extrato.totalPaginas}</span>
              <button className="secundario" disabled={pagina + 1 >= extrato.totalPaginas} onClick={() => setPagina(pagina + 1)}>Próxima</button>
            </div>
          )}
        </section>
      )}
      {editando && <Formulario atual={editando === 'nova' ? undefined : editando} categorias={categorias} aoFechar={() => setEditando(undefined)} aoSalvar={recarregar} />}
    </>
  )
}

function Formulario({ atual, categorias, aoFechar, aoSalvar }: { atual?: Movimentacao; categorias: Categoria[]; aoFechar: () => void; aoSalvar: () => void }) {
  const [tipo, setTipo] = useState<Tipo>(atual?.tipo ?? 'DESPESA')
  async function salvar(dados: FormData) {
    const corpo = { tipo, categoriaId: idDoFormulario(dados), descricao: dados.get('descricao'), valor: valorDoFormulario(dados), data: dados.get('data') || null }
    if (atual) await api.alterar(`/movimentacoes/${atual.id}`, corpo)
    else await api.criar('/movimentacoes', corpo)
    aoSalvar()
  }
  return (
    <JanelaFormulario titulo={atual ? 'Editar movimentação' : 'Nova movimentação'} acao="Salvar movimentação" aoFechar={aoFechar} aoSalvar={salvar}>
      {(erros) => (
        <>
          <EscolhaTipo tipo={tipo} aoMudar={setTipo} />
          <Campo rotulo="Valor (R$)" erro={erros.valor}><input name="valor" inputMode="decimal" placeholder="0,00" autoFocus defaultValue={atual && valorParaCampo(atual.valor)} /></Campo>
          <Campo rotulo="Descrição" erro={erros.descricao}><input name="descricao" maxLength={120} defaultValue={atual?.descricao} /></Campo>
          <Campo rotulo="Categoria" erro={erros.categoriaId}>
            <select key={`${tipo}-${categorias.length}`} name="categoriaId" defaultValue={atual?.tipo === tipo ? atual.categoria.id : ''}>
              <option value="">Escolha</option><OpcoesCategoria categorias={categorias} tipo={tipo} atual={atual?.categoria.id} />
            </select>
          </Campo>
          <Campo rotulo="Data" erro={erros.data}><input name="data" type="date" defaultValue={atual?.data ?? hojeISO()} /></Campo>
        </>
      )}
    </JanelaFormulario>
  )
}
