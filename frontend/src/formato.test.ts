import { describe, expect, it } from 'vitest'
import { dataBR, lerValor, limitesDoMes, somarMeses } from './formato'

describe('lerValor', () => {
  it.each([
    ['1.234,56', 1234.56], ['1234,5', 1234.5], ['12.50', 12.5], ['1.234', 1234], ['R$ 80', 80], ['0,01', 0.01],
  ])('entende %s', (texto, esperado) => expect(lerValor(texto)).toBe(esperado))
  it.each(['', '0', '-5', 'abc', '1,234', '1,2,3'])('recusa "%s"', (texto) => expect(lerValor(texto)).toBeNull())
})

describe('datas', () => {
  it('vira o ano', () => {
    expect(somarMeses('2026-12', 1)).toBe('2027-01')
    expect(somarMeses('2026-01', -1)).toBe('2025-12')
  })
  it('acha o último dia do mês', () => expect(limitesDoMes('2028-02').fim).toBe('2028-02-29'))
  it('formata sem deslocar o dia', () => expect(dataBR('2026-12-01')).toBe('01/12/2026'))
})
