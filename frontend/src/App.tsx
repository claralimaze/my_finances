import { useEffect, useState } from 'react'
import { Navigate, NavLink, Route, Routes } from 'react-router'
import { guardarSessao, lerSessao } from './api'
import { Categorias } from './paginas/Categorias'
import { Entrar } from './paginas/Entrar'
import { Movimentacoes } from './paginas/Movimentacoes'
import { Orcamentos } from './paginas/Orcamentos'
import { Painel } from './paginas/Painel'
import { Recorrencias } from './paginas/Recorrencias'
import type { Sessao } from './tipos'

const PAGINAS = [
  ['/', 'Painel'], ['/movimentacoes', 'Movimentações'], ['/recorrencias', 'Recorrências'],
  ['/orcamento', 'Orçamento'], ['/categorias', 'Categorias'],
] as const

export function App() {
  const [sessao, setSessao] = useState(lerSessao)
  const [expirou, setExpirou] = useState(false)

  const mudar = (nova: Sessao | null) => { guardarSessao(nova); setSessao(nova); setExpirou(false) }

  useEffect(() => {
    const sair = () => { guardarSessao(null); setSessao(null); setExpirou(true) }
    window.addEventListener('sessao-expirada', sair)
    return () => window.removeEventListener('sessao-expirada', sair)
  }, [])

  if (!sessao) return <Entrar aoEntrar={mudar} aviso={expirou ? 'Sua sessão terminou. Entre de novo para continuar.' : undefined} />

  return (
    <div className="app">
      <header className="topo">
        <nav aria-label="Principal">
          {PAGINAS.map(([caminho, nome]) => <NavLink key={caminho} to={caminho} end={caminho === '/'}>{nome}</NavLink>)}
        </nav>
        <div className="conta"><span>{sessao.nome}</span><button className="discreto" onClick={() => mudar(null)}>Sair</button></div>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Painel />} />
          <Route path="/movimentacoes" element={<Movimentacoes />} />
          <Route path="/recorrencias" element={<Recorrencias />} />
          <Route path="/orcamento" element={<Orcamentos />} />
          <Route path="/categorias" element={<Categorias />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}
