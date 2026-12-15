import { useState } from 'react'
import { Link } from 'react-router'
import { api } from '../api'
import { Aviso, SeletorMes } from '../componentes/basicos'
import { GraficoEvolucao } from '../componentes/GraficoEvolucao'
import { ListaOrcamentos } from '../componentes/ListaOrcamentos'
import { ReguaDoMes } from '../componentes/ReguaDoMes'
import { mesAtual, moeda, porcento } from '../formato'
import type { Relatorio } from '../tipos'
import { useDados } from '../useDados'

const comparar = (v: number | null) =>
  v === null ? 'Sem base no mês anterior' : v === 0 ? 'Igual ao mês anterior' : `${porcento(Math.abs(v))} ${v > 0 ? 'a mais' : 'a menos'} que no mês anterior`

export function Painel() {
  const [mes, setMes] = useState(mesAtual)
  const [erroArquivo, setErroArquivo] = useState<string>()
  const { dados: r, erro } = useDados(mes, () => api.buscar<Relatorio>('/relatorios/mensal', { mes }))

  async function exportar(formato: 'pdf' | 'csv') {
    setErroArquivo(undefined)
    try { await api.baixar(`/relatorios/mensal/${formato}?mes=${mes}`, `relatorio-${mes}.${formato}`) }
    catch (e) { setErroArquivo((e as Error).message) }
  }

  const maior = r?.despesasPorCategoria[0]?.total ?? 1
  const vazio = r && r.evolucao.every((p) => p.receitas === 0 && p.despesas === 0) && !r.previsao?.receitasAVencer && !r.previsao?.despesasAVencer

  return (
    <>
      <div className="cabecalho">
        <SeletorMes mes={mes} aoMudar={setMes} />
        <div className="acoes">
          <button className="secundario" onClick={() => exportar('pdf')}>Baixar PDF</button>
          <button className="secundario" onClick={() => exportar('csv')}>Baixar CSV</button>
        </div>
      </div>
      <Aviso>{erro ?? erroArquivo}</Aviso>
      {vazio && <p className="vazio">Nada registrado ainda. <Link to="/movimentacoes">Registre sua primeira movimentação</Link> para ver o painel ganhar forma.</p>}
      {r && !vazio && (
        <div className="painel">
          <section className="destaque">
            <dl>
              <div><dt>Saldo do mês</dt><dd>{moeda(r.resumo.saldo)}</dd><small>{r.resumo.taxaPoupanca === null ? 'Sem receita no mês' : r.resumo.taxaPoupanca >= 0 ? `${porcento(r.resumo.taxaPoupanca)} da receita` : 'Gastos acima da receita'}</small></div>
              <div><dt>Receitas</dt><dd>{moeda(r.resumo.receitas)}</dd><small>{comparar(r.comparativo.receitas)}</small></div>
              <div><dt>Despesas</dt><dd>{moeda(r.resumo.despesas)}</dd><small>{comparar(r.comparativo.despesas)}</small></div>
            </dl>
            <ReguaDoMes relatorio={r} />
          </section>
          <section>
            <h2>Últimos seis meses</h2>
            <GraficoEvolucao pontos={r.evolucao} />
          </section>
          <section>
            <h2>Para onde foi o dinheiro</h2>
            {r.despesasPorCategoria.length === 0 ? <p className="suave">Nenhuma despesa neste mês.</p> : (
              <ul className="barras">{r.despesasPorCategoria.map((c) => (
                <li key={c.categoriaId}>
                  <div className="linha"><span>{c.categoria}</span><span className="valor">{moeda(c.total)} <small>{porcento(c.percentual)}</small></span></div>
                  <i style={{ width: `${(c.total / maior) * 100}%`, background: c.cor }} />
                </li>
              ))}</ul>
            )}
          </section>
          <section className="larga">
            <div className="linha"><h2>Orçamento</h2><Link to="/orcamento">Ajustar limites</Link></div>
            {r.orcamentos.length ? <ListaOrcamentos orcamentos={r.orcamentos} /> : <p className="suave">Nenhum limite definido para este mês.</p>}
          </section>
        </div>
      )}
    </>
  )
}
