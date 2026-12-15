import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { compacto, moeda, nomeMes } from '../formato'
import type { PontoMensal } from '../tipos'

const NOMES: Record<string, string> = { receitas: 'Receitas', despesas: 'Despesas' }

export function GraficoEvolucao({ pontos }: { pontos: PontoMensal[] }) {
  return (
    <>
      <ul className="legenda"><li><i className="receita" />Receitas</li><li><i className="despesa" />Despesas</li></ul>
      <div className="grafico" aria-hidden="true">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={pontos} barGap={2} barCategoryGap="28%" margin={{ top: 4, right: 0, bottom: 0, left: 0 }}>
            <CartesianGrid vertical={false} stroke="var(--linha)" />
            <XAxis dataKey="mes" tickFormatter={(m: string) => nomeMes(m, 'curto')} tickLine={false} axisLine={{ stroke: 'var(--linha)' }} tick={{ fill: 'var(--suave)', fontSize: 13 }} />
            <YAxis tickFormatter={compacto} tickLine={false} axisLine={false} width={52} tick={{ fill: 'var(--suave)', fontSize: 13 }} />
            <Tooltip cursor={{ fill: 'var(--fundo)' }} isAnimationActive={false}
              labelFormatter={(m) => nomeMes(String(m))} formatter={(v, n) => [moeda(Number(v)), NOMES[String(n)]]}
              contentStyle={{ border: '1px solid var(--linha)', borderRadius: 8 }} itemStyle={{ color: 'var(--tinta)' }} labelStyle={{ fontWeight: 650 }} />
            <Bar dataKey="receitas" fill="var(--receita)" radius={[4, 4, 0, 0]} maxBarSize={26} isAnimationActive={false} />
            <Bar dataKey="despesas" fill="var(--despesa)" radius={[4, 4, 0, 0]} maxBarSize={26} isAnimationActive={false} />
          </BarChart>
        </ResponsiveContainer>
      </div>
      <details>
        <summary>Ver em tabela</summary>
        <div className="rolagem"><table>
          <thead><tr><th>Mês</th><th className="num">Receitas</th><th className="num">Despesas</th><th className="num">Saldo</th></tr></thead>
          <tbody>{pontos.map((p) => (
            <tr key={p.mes}><td>{nomeMes(p.mes)}</td><td className="num">{moeda(p.receitas)}</td><td className="num">{moeda(p.despesas)}</td><td className="num">{moeda(p.saldo)}</td></tr>
          ))}</tbody>
        </table></div>
      </details>
    </>
  )
}
