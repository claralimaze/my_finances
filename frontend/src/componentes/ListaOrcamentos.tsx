import type { ReactNode } from 'react'
import { moeda, porcento } from '../formato'
import type { Orcamento } from '../tipos'
import { NomeCategoria } from './basicos'

const STATUS = { DENTRO: '✓ Dentro do limite', ATENCAO: '! Perto do limite', ESTOURADO: '✕ Limite ultrapassado' }

export function ListaOrcamentos({ orcamentos, acoes }: { orcamentos: Orcamento[]; acoes?: (o: Orcamento) => ReactNode }) {
  return (
    <ul className="orcamentos">
      {orcamentos.map((o) => {
        const s = o.situacao
        return (
          <li key={o.id} className={s.status.toLowerCase()}>
            <div className="linha">
              {o.categoria ? <NomeCategoria categoria={o.categoria} /> : <strong>Geral do mês</strong>}
              <span className="valor">{moeda(s.gasto)} de {moeda(s.limite)}</span>
            </div>
            <div className="medidor" role="img" aria-label={`${porcento(s.percentual)} do limite usado`}><i style={{ width: `${Math.min(s.percentual, 100)}%` }} /></div>
            <div className="linha detalhe">
              <span><span className="status">{STATUS[s.status]}</span>{' '}
                {s.restante < 0 ? `em ${moeda(-s.restante)}` : s.disponivelPorDia !== null && `(até ${moeda(s.disponivelPorDia)} por dia)`}</span>
              {acoes?.(o)}
            </div>
          </li>
        )
      })}
    </ul>
  )
}
