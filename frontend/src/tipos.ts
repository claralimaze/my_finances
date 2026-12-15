export type Tipo = 'RECEITA' | 'DESPESA'
export type Frequencia = 'SEMANAL' | 'MENSAL' | 'ANUAL'

export interface Sessao { token: string; nome: string; email: string }
export interface Categoria { id: number; nome: string; tipo: Tipo; cor: string; arquivada: boolean }

export interface Movimentacao {
  id: number; tipo: Tipo; categoria: Categoria; descricao: string; valor: number; data: string; recorrente: boolean
}
export interface Extrato {
  itens: Movimentacao[]; pagina: number; totalPaginas: number; totalItens: number
  receitas: number; despesas: number; saldo: number
}
export interface Recorrencia {
  id: number; tipo: Tipo; categoria: Categoria; descricao: string; valor: number; frequencia: Frequencia
  inicio: string; fim: string | null; ativa: boolean; proximoVencimento: string | null
}
export interface Orcamento {
  id: number
  categoria: Categoria | null
  situacao: {
    limite: number; gasto: number; restante: number; percentual: number
    status: 'DENTRO' | 'ATENCAO' | 'ESTOURADO'; disponivelPorDia: number | null
  }
}
export interface TotalCategoria { categoriaId: number; categoria: string; cor: string; total: number; percentual: number }
export interface PontoMensal { mes: string; receitas: number; despesas: number; saldo: number }
export interface Relatorio {
  mes: string
  resumo: { receitas: number; despesas: number; saldo: number; taxaPoupanca: number | null }
  comparativo: { receitas: number | null; despesas: number | null }
  previsao: { receitasAVencer: number; despesasAVencer: number; saldoPrevisto: number } | null
  despesasPorCategoria: TotalCategoria[]
  receitasPorCategoria: TotalCategoria[]
  evolucao: PontoMensal[]
  orcamentos: Orcamento[]
}
