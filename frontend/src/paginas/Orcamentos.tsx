import { useState } from 'react'
import { api } from '../api'
import { Aviso, Campo, JanelaFormulario, OpcoesCategoria, SeletorMes } from '../componentes/basicos'
import { ListaOrcamentos } from '../componentes/ListaOrcamentos'
import { idDoFormulario, valorDoFormulario } from '../componentes/valorFormulario'
import { mesAtual, valorParaCampo } from '../formato'
import type { Categoria, Orcamento } from '../tipos'
import { useDados } from '../useDados'

export function Orcamentos() {
  const [mes, setMes] = useState(mesAtual)
  const [editando, setEditando] = useState<Orcamento | 'novo'>()
  const [recado, setRecado] = useState<string>()
  const { dados: categorias = [] } = useDados('categorias', () => api.buscar<Categoria[]>('/categorias'))
  const { dados: lista, erro, recarregar } = useDados(mes, () => api.buscar<Orcamento[]>('/orcamentos', { mes }))

  async function agir(acao: () => Promise<string | undefined>) {
    setRecado(undefined)
    try { setRecado(await acao()); recarregar() } catch (e) { setRecado((e as Error).message) }
  }
  const copiar = () => agir(async () => {
    const { copiados } = await api.criar<{ copiados: number }>(`/orcamentos/copiar-anterior?mes=${mes}`)
    return copiados ? undefined : 'O mês anterior não tem outros limites para copiar.'
  })
  const remover = (o: Orcamento) => agir(async () => { await api.remover(`/orcamentos/${o.id}`); return undefined })

  async function salvar(dados: FormData) {
    const categoriaId = editando === 'novo' ? idDoFormulario(dados) : editando?.categoria?.id ?? null
    await api.alterar('/orcamentos', { mes, categoriaId, limite: valorDoFormulario(dados, 'limite') })
    recarregar()
  }

  const usadas = new Set(lista?.map((o) => o.categoria?.id ?? null))
  const atual = editando === 'novo' ? undefined : editando

  return (
    <>
      <div className="cabecalho">
        <SeletorMes mes={mes} aoMudar={(m) => { setMes(m); setRecado(undefined) }} />
        <div className="acoes"><button className="secundario" onClick={copiar}>Copiar do mês anterior</button><button onClick={() => setEditando('novo')}>Definir limite</button></div>
      </div>
      <Aviso>{erro ?? recado}</Aviso>
      {lista?.length === 0 && <p className="vazio">Defina um limite geral ou por categoria. Você recebe um alerta aqui ao passar de 80%.</p>}
      {!!lista?.length && <section><ListaOrcamentos orcamentos={lista} acoes={(o) => (
        <span className="acoes">
          <button className="discreto" aria-label={`Alterar limite: ${o.categoria?.nome ?? 'geral'}`} onClick={() => setEditando(o)}>Alterar</button>
          <button className="discreto" aria-label={`Remover limite: ${o.categoria?.nome ?? 'geral'}`} onClick={() => remover(o)}>Remover</button>
        </span>
      )} /></section>}
      {editando && (
        <JanelaFormulario titulo={atual ? `Limite de ${atual.categoria?.nome ?? 'todo o mês'}` : 'Definir limite'} acao="Salvar limite" aoFechar={() => setEditando(undefined)} aoSalvar={salvar}>
          {(erros) => (
            <>
              {!atual && <Campo rotulo="Vale para" erro={erros.categoriaId}>
                <select name="categoriaId">
                  {!usadas.has(null) && <option value="">Todas as despesas do mês</option>}
                  <OpcoesCategoria categorias={categorias.filter((c) => !usadas.has(c.id))} tipo="DESPESA" />
                </select>
              </Campo>}
              <Campo rotulo="Limite (R$)" erro={erros.limite}><input name="limite" inputMode="decimal" placeholder="0,00" autoFocus defaultValue={atual && valorParaCampo(atual.situacao.limite)} /></Campo>
            </>
          )}
        </JanelaFormulario>
      )}
    </>
  )
}
