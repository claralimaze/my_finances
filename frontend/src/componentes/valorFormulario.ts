import { ErroApi } from '../api'
import { lerValor } from '../formato'

export function valorDoFormulario(dados: FormData, campo = 'valor') {
  const valor = lerValor(String(dados.get(campo) ?? ''))
  if (valor === null) throw new ErroApi('Confira os campos destacados.', { [campo]: 'Digite um valor maior que zero, como 1.234,56' })
  return valor
}

/** Campo vazio vira null, que é como a API entende "não informado". */
export const ouNulo = (valor: FormDataEntryValue | null) => (valor ? String(valor) : null)
export const idDoFormulario = (dados: FormData) => (dados.get('categoriaId') ? Number(dados.get('categoriaId')) : null)
