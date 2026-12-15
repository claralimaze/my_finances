const moedaBR = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const numeroBR = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 })
const compactoBR = new Intl.NumberFormat('pt-BR', { notation: 'compact', maximumFractionDigits: 1 })

export const moeda = (valor: number) => moedaBR.format(valor)
export const compacto = (valor: number) => compactoBR.format(valor)
export const porcento = (valor: number) => `${numeroBR.format(valor)}%`

/** "2026-12-05" vira "05/12/2026" sem passar por Date, que deslocaria o dia por causa do fuso. */
export const dataBR = (iso: string) => iso.split('-').reverse().join('/')

const doisDigitos = (n: number) => String(n).padStart(2, '0')
export const hojeISO = (d = new Date()) => `${d.getFullYear()}-${doisDigitos(d.getMonth() + 1)}-${doisDigitos(d.getDate())}`
export const mesAtual = () => hojeISO().slice(0, 7)

export function somarMeses(mes: string, quantidade: number) {
  const [ano, m] = mes.split('-').map(Number) as [number, number]
  return hojeISO(new Date(ano, m - 1 + quantidade, 1)).slice(0, 7)
}

export function limitesDoMes(mes: string) {
  const [ano, m] = mes.split('-').map(Number) as [number, number]
  return { inicio: `${mes}-01`, fim: hojeISO(new Date(ano, m, 0)) }
}

export function nomeMes(mes: string, formato: 'longo' | 'curto' = 'longo') {
  const [ano, m] = mes.split('-').map(Number) as [number, number]
  const texto = new Intl.DateTimeFormat('pt-BR', formato === 'longo' ? { month: 'long', year: 'numeric' } : { month: 'short' })
    .format(new Date(ano, m - 1, 1))
  return texto.replace('.', '')
}

/**
 * Lê um valor digitado em português: "1.234,56", "1234,56", "12.50" e "R$ 80".
 * Sem vírgula, um ponto seguido de três dígitos é separador de milhar. Devolve null se não for um valor válido.
 */
export function lerValor(texto: string): number | null {
  let limpo = texto.replace(/R\$|\s/g, '')
  if (limpo.includes(',')) limpo = limpo.replace(/\./g, '').replace(',', '.')
  else if (/^\d{1,3}(\.\d{3})+$/.test(limpo)) limpo = limpo.replace(/\./g, '')
  if (!/^\d{1,12}(\.\d{1,2})?$/.test(limpo)) return null
  const valor = Number(limpo)
  return valor > 0 ? valor : null
}

export const valorParaCampo = (valor: number) => valor.toFixed(2).replace('.', ',')
