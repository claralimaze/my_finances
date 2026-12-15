import { type FormEvent, useState } from 'react'
import { api, ErroApi } from '../api'
import { Aviso, Campo } from '../componentes/basicos'
import type { Sessao } from '../tipos'

export function Entrar({ aoEntrar, aviso }: { aoEntrar: (s: Sessao) => void; aviso?: string }) {
  const [criando, setCriando] = useState(false)
  const [erro, setErro] = useState<ErroApi>()
  const [enviando, setEnviando] = useState(false)

  async function enviar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const dados = Object.fromEntries(new FormData(e.currentTarget))
    setEnviando(true)
    setErro(undefined)
    try {
      aoEntrar(await api.criar<Sessao>(criando ? '/auth/cadastro' : '/auth/login', dados))
    } catch (falha) {
      setErro(falha as ErroApi)
      setEnviando(false)
    }
  }

  return (
    <main className="entrar">
      <form onSubmit={enviar}>
        <h1>{criando ? 'Crie sua conta' : 'Entre nas suas finanças'}</h1>
        <Aviso>{erro?.message ?? aviso}</Aviso>
        {criando && <Campo rotulo="Nome" erro={erro?.campos.nome}><input name="nome" autoComplete="name" required maxLength={100} /></Campo>}
        <Campo rotulo="E-mail" erro={erro?.campos.email}><input name="email" type="email" autoComplete="email" required /></Campo>
        <Campo rotulo="Senha" erro={erro?.campos.senha} ajuda={criando ? 'Pelo menos 8 caracteres' : undefined}>
          <input name="senha" type="password" autoComplete={criando ? 'new-password' : 'current-password'} required minLength={criando ? 8 : undefined} maxLength={72} />
        </Campo>
        <button disabled={enviando}>{criando ? 'Criar conta' : 'Entrar'}</button>
        <button type="button" className="discreto" onClick={() => { setCriando(!criando); setErro(undefined) }}>
          {criando ? 'Já tenho conta' : 'Criar uma conta'}
        </button>
      </form>
    </main>
  )
}
