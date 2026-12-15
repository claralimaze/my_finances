import { moeda } from '../formato'
import type { Relatorio } from '../tipos'

/** A receita do mês como uma régua: o que já saiu, o que ainda vai sair e o que sobra. */
export function ReguaDoMes({ relatorio: { resumo, previsao } }: { relatorio: Relatorio }) {
  const entra = resumo.receitas + (previsao?.receitasAVencer ?? 0)
  const aVencer = previsao?.despesasAVencer ?? 0
  const sai = resumo.despesas + aVencer
  const sobra = entra - sai
  const total = Math.max(entra, sai)
  if (total === 0) return null

  const partes = [
    { nome: 'Gasto', valor: resumo.despesas, classe: 'gasto' },
    { nome: 'A vencer', valor: aVencer, classe: 'a-vencer' },
    { nome: 'Livre', valor: Math.max(sobra, 0), classe: 'livre' },
  ].filter((p) => p.valor > 0)

  return (
    <div className="regua">
      <p>{sobra >= 0
        ? <>De {moeda(entra)} que entram no mês, sobram <strong>{moeda(sobra)}</strong>.</>
        : <>As despesas passam das receitas em <strong>{moeda(-sobra)}</strong>.</>}</p>
      <div className="trilho" aria-hidden="true">
        {partes.map((p) => <i key={p.nome} className={p.classe} style={{ flexGrow: p.valor / total }} />)}
        {sobra < 0 && entra > 0 && <b style={{ left: `${(entra / total) * 100}%` }} />}
      </div>
      <ul className="legenda">
        {partes.map((p) => <li key={p.nome}><i className={p.classe} />{p.nome} <strong>{moeda(p.valor)}</strong></li>)}
        {sobra < 0 && entra > 0 && <li><i className="marca" />Receitas <strong>{moeda(entra)}</strong></li>}
      </ul>
    </div>
  )
}
