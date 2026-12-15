package br.com.financas.relatorio;

import br.com.financas.dominio.PontoMensal;
import br.com.financas.dominio.Resumo;
import br.com.financas.dominio.TotalCategoria;
import br.com.financas.orcamento.OrcamentoController.OrcamentoResponse;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/** @param previsao nula em meses encerrados, quando já não há o que prever */
public record RelatorioMensal(YearMonth mes, Resumo resumo, Comparativo comparativo, Previsao previsao,
                              List<TotalCategoria> despesasPorCategoria, List<TotalCategoria> receitasPorCategoria,
                              List<PontoMensal> evolucao, List<OrcamentoResponse> orcamentos) {

    /** Variação em % sobre o mês anterior; nula quando o mês anterior foi zero. */
    public record Comparativo(BigDecimal receitas, BigDecimal despesas) {}

    /** O que as recorrências ainda vão lançar no mês, e o saldo depois disso. */
    public record Previsao(BigDecimal receitasAVencer, BigDecimal despesasAVencer, BigDecimal saldoPrevisto) {}
}
