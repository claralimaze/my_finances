import type { Sessao } from './tipos'

const CHAVE = 'financas.sessao'

export class ErroApi extends Error {
  constructor(mensagem: string, readonly campos: Record<string, string> = {}) { super(mensagem) }
}

export function lerSessao(): Sessao | null {
  try {
    const salvo = sessionStorage.getItem(CHAVE)
    return salvo ? (JSON.parse(salvo) as Sessao) : null
  } catch { return null }
}

export function guardarSessao(sessao: Sessao | null) {
  if (sessao) sessionStorage.setItem(CHAVE, JSON.stringify(sessao))
  else sessionStorage.removeItem(CHAVE)
}

async function chamar(metodo: string, caminho: string, corpo?: unknown): Promise<Response> {
  const sessao = lerSessao()
  let resposta: Response
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: metodo,
      headers: {
        ...(corpo !== undefined && { 'Content-Type': 'application/json' }),
        ...(sessao && { Authorization: `Bearer ${sessao.token}` }),
      },
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    throw new ErroApi('Sem conexão com o servidor. Verifique sua internet e tente de novo.')
  }
  if (resposta.ok) return resposta
  if (resposta.status === 401 && sessao) window.dispatchEvent(new Event('sessao-expirada'))
  const problema = await resposta.json().catch(() => null) as { detail?: string; campos?: Record<string, string> } | null
  throw new ErroApi(problema?.detail ?? 'O servidor não conseguiu responder. Tente de novo em instantes.', problema?.campos)
}

async function comCorpo<T>(resposta: Promise<Response>): Promise<T> {
  const r = await resposta
  return (r.status === 204 ? undefined : await r.json()) as T
}

type Parametros = Record<string, string | number | undefined>
const consulta = (p: Parametros) => {
  const q = new URLSearchParams()
  for (const [k, v] of Object.entries(p)) if (v !== undefined && v !== '') q.set(k, String(v))
  return q.size ? `?${q}` : ''
}

export const api = {
  buscar: <T>(caminho: string, p: Parametros = {}) => comCorpo<T>(chamar('GET', caminho + consulta(p))),
  criar: <T>(caminho: string, corpo?: unknown) => comCorpo<T>(chamar('POST', caminho, corpo)),
  alterar: <T>(caminho: string, corpo: unknown) => comCorpo<T>(chamar('PUT', caminho, corpo)),
  remover: (caminho: string) => comCorpo<void>(chamar('DELETE', caminho)),
  /** Baixa por fetch porque um link comum não envia o token. */
  async baixar(caminho: string, nome: string) {
    const url = URL.createObjectURL(await (await chamar('GET', caminho)).blob())
    const link = document.createElement('a')
    link.href = url
    link.download = nome
    link.click()
    setTimeout(() => URL.revokeObjectURL(url), 10_000)
  },
}
