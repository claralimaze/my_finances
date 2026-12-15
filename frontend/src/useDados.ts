import { useCallback, useEffect, useState } from 'react'

/** Carrega dados quando a chave muda. Mantém os anteriores na tela enquanto busca os novos. */
export function useDados<T>(chave: string, buscar: () => Promise<T>) {
  const [dados, setDados] = useState<T>()
  const [erro, setErro] = useState<string>()
  const [versao, setVersao] = useState(0)

  useEffect(() => {
    let atual = true // ignora respostas antigas que chegam depois de uma nova busca
    buscar().then(
      (d) => { if (atual) { setDados(d); setErro(undefined) } },
      (e: Error) => { if (atual) setErro(e.message) },
    )
    return () => { atual = false }
    // `buscar` é recriada a cada render; quem decide quando recarregar é a chave.
  }, [chave, versao])

  return { dados, erro, recarregar: useCallback(() => setVersao((v) => v + 1), []) }
}
